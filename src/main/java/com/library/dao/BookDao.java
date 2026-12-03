package com.library.dao;

import com.library.dto.BookDto;
import com.library.dto.PagedResult;
import com.library.exception.AppException;
import com.library.model.Author;
import com.library.model.Book;
import com.library.model.BookCopy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** DAO bang books + book_copies + book_authors (gop theo CONTRACT). */
public class BookDao extends BaseDao {

    private static final String BOOK_COLS = "id, isbn, title, category_id, publisher_id, published_year, "
            + "language, pages, description, cover_image, total_copies, available_copies, status, "
            + "created_at, updated_at, deleted_at";
    private static final String COPY_COLS = "id, copy_code, barcode, book_id, shelf_id, status, "
            + "condition_note, acquired_date, created_at, updated_at, deleted_at";

    // ---------------- Book ----------------

    public Book findById(int id) {
        String sql = "SELECT " + BOOK_COLS + " FROM books WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapBook(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim sach theo id: " + e.getMessage(), e);
        }
    }

    public Book findById(Connection conn, int id) {
        String sql = "SELECT " + BOOK_COLS + " FROM books WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapBook(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim sach theo id: " + e.getMessage(), e);
        }
    }

    public List<Book> findAll() {
        String sql = "SELECT " + BOOK_COLS + " FROM books WHERE deleted_at IS NULL ORDER BY title";
        List<Book> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapBook(rs));
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay danh sach sach: " + e.getMessage(), e);
        }
        return list;
    }

    public Book findByIsbn(String isbn) {
        String sql = "SELECT " + BOOK_COLS + " FROM books WHERE isbn = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapBook(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim sach theo ISBN: " + e.getMessage(), e);
        }
    }

    /**
     * Tim kiem sach kem ten danh muc/NXB/tac gia. sortBy chi nhan gia tri trong whitelist
     * (title/newest/year/available) de tranh SQL injection qua ORDER BY.
     */
    public PagedResult<BookDto> search(String keyword, Integer categoryId, Integer authorId,
                                       Integer publisherId, int page, int pageSize, String sortBy) {
        int safePage = Math.max(1, page);
        int safeSize = pageSize <= 0 ? 10 : pageSize;
        int offset = (safePage - 1) * safeSize;
        String like = (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim() + "%";

        StringBuilder where = new StringBuilder("WHERE b.deleted_at IS NULL");
        List<Object> params = new ArrayList<>();
        if (like != null) {
            where.append(" AND (b.title LIKE ? OR b.isbn LIKE ?)");
            params.add(like);
            params.add(like);
        }
        if (categoryId != null) {
            where.append(" AND b.category_id = ?");
            params.add(categoryId);
        }
        if (publisherId != null) {
            where.append(" AND b.publisher_id = ?");
            params.add(publisherId);
        }
        if (authorId != null) {
            where.append(" AND ba.author_id = ?");
            params.add(authorId);
        }
        String orderBy = switch (sortBy == null ? "" : sortBy) {
            case "newest" -> "b.created_at DESC";
            case "year" -> "b.published_year DESC";
            case "available" -> "b.available_copies DESC";
            default -> "b.title ASC";
        };
        String from = "FROM books b "
                + "LEFT JOIN categories c ON c.id = b.category_id "
                + "LEFT JOIN publishers p ON p.id = b.publisher_id "
                + "LEFT JOIN book_authors ba ON ba.book_id = b.id "
                + "LEFT JOIN authors a ON a.id = ba.author_id ";
        String countSql = "SELECT COUNT(DISTINCT b.id) " + from + where;
        String sql = "SELECT b.*, c.name AS category_name, p.name AS publisher_name, "
                + "GROUP_CONCAT(a.name SEPARATOR ', ') AS author_names "
                + from + where + " GROUP BY b.id ORDER BY " + orderBy + " LIMIT ? OFFSET ?";

        long total = 0;
        List<BookDto> items = new ArrayList<>();
        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                bindParams(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getLong(1);
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int idx = bindParams(ps, params);
                ps.setInt(idx++, safeSize);
                ps.setInt(idx, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(mapBookDto(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim kiem sach: " + e.getMessage(), e);
        }
        return PagedResult.of(items, safePage, safeSize, total);
    }

    private int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int idx = 1;
        for (Object p : params) {
            if (p instanceof String s) {
                ps.setString(idx++, s);
            } else if (p instanceof Integer i) {
                ps.setInt(idx++, i);
            } else {
                ps.setObject(idx++, p);
            }
        }
        return idx;
    }

    public int insert(Book book) {
        try (Connection conn = getConnection()) {
            return insert(conn, book);
        } catch (SQLException e) {
            throw new AppException("Loi them sach: " + e.getMessage(), e);
        }
    }

    public int insert(Connection conn, Book book) {
        String sql = "INSERT INTO books(isbn, title, category_id, publisher_id, published_year, language, "
                + "pages, description, cover_image, total_copies, available_copies, status) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            setIntOrNull(ps, 3, book.getCategoryId());
            setIntOrNull(ps, 4, book.getPublisherId());
            setIntOrNull(ps, 5, book.getPublishedYear());
            ps.setString(6, book.getLanguage() == null ? "vi" : book.getLanguage());
            setIntOrNull(ps, 7, book.getPages());
            setStringOrNull(ps, 8, book.getDescription());
            setStringOrNull(ps, 9, book.getCoverImage());
            ps.setInt(10, book.getTotalCopies());
            ps.setInt(11, book.getAvailableCopies());
            ps.setString(12, book.getStatus() == null ? "ACTIVE" : book.getStatus());
            ps.executeUpdate();
            int id = generatedId(ps);
            book.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them sach: " + e.getMessage(), e);
        }
    }

    public boolean update(Book book) {
        try (Connection conn = getConnection()) {
            return update(conn, book);
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat sach: " + e.getMessage(), e);
        }
    }

    public boolean update(Connection conn, Book book) {
        String sql = "UPDATE books SET isbn = ?, title = ?, category_id = ?, publisher_id = ?, "
                + "published_year = ?, language = ?, pages = ?, description = ?, cover_image = ?, "
                + "total_copies = ?, available_copies = ?, status = ? WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            setIntOrNull(ps, 3, book.getCategoryId());
            setIntOrNull(ps, 4, book.getPublisherId());
            setIntOrNull(ps, 5, book.getPublishedYear());
            ps.setString(6, book.getLanguage());
            setIntOrNull(ps, 7, book.getPages());
            setStringOrNull(ps, 8, book.getDescription());
            setStringOrNull(ps, 9, book.getCoverImage());
            ps.setInt(10, book.getTotalCopies());
            ps.setInt(11, book.getAvailableCopies());
            ps.setString(12, book.getStatus());
            ps.setInt(13, book.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat sach: " + e.getMessage(), e);
        }
    }

    public boolean softDelete(int bookId) {
        String sql = "UPDATE books SET deleted_at = NOW(), status = 'INACTIVE' WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi xoa sach: " + e.getMessage(), e);
        }
    }

    /** Tang/giam available_copies theo delta (am duoc). Dung trong transaction. */
    public boolean updateAvailableCopies(Connection conn, int bookId, int delta) {
        String sql = "UPDATE books SET available_copies = available_copies + ? "
                + "WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat available_copies: " + e.getMessage(), e);
        }
    }

    /** Dieu chinh dong thoi total_copies va available_copies (them ban sao moi...). */
    public boolean adjustCopies(Connection conn, int bookId, int totalDelta, int availableDelta) {
        String sql = "UPDATE books SET total_copies = total_copies + ?, available_copies = available_copies + ? "
                + "WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, totalDelta);
            ps.setInt(2, availableDelta);
            ps.setInt(3, bookId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat so luong sach: " + e.getMessage(), e);
        }
    }

    // ---------------- Tac gia cua sach ----------------

    public List<Author> findAuthorsByBook(int bookId) {
        String sql = "SELECT a.id, a.name, a.bio, a.birth_year, a.created_at, a.updated_at, a.deleted_at "
                + "FROM authors a JOIN book_authors ba ON ba.author_id = a.id "
                + "WHERE ba.book_id = ? AND a.deleted_at IS NULL ORDER BY a.name";
        List<Author> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(AuthorDao.mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay tac gia cua sach: " + e.getMessage(), e);
        }
        return list;
    }

    public List<String> findAuthorNamesByBook(int bookId) {
        List<String> names = new ArrayList<>();
        for (Author a : findAuthorsByBook(bookId)) {
            names.add(a.getName());
        }
        return names;
    }

    /** Thay toan bo lien ket tac gia cua sach (xoa cu, them moi). Dung trong transaction. */
    public void setBookAuthors(Connection conn, int bookId, List<Integer> authorIds) {
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM book_authors WHERE book_id = ?")) {
            del.setInt(1, bookId);
            del.executeUpdate();
        } catch (SQLException e) {
            throw new AppException("Loi xoa lien ket tac gia: " + e.getMessage(), e);
        }
        if (authorIds == null || authorIds.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO book_authors(book_id, author_id) VALUES(?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Integer authorId : authorIds) {
                if (authorId == null) {
                    continue;
                }
                ps.setInt(1, bookId);
                ps.setInt(2, authorId);
                ps.addBatch();
            }
            ps.executeBatch();
        } catch (SQLException e) {
            throw new AppException("Loi them lien ket tac gia: " + e.getMessage(), e);
        }
    }

    // ---------------- BookCopy ----------------

    public List<BookCopy> findCopiesByBook(int bookId) {
        String sql = "SELECT " + COPY_COLS + " FROM book_copies WHERE book_id = ? AND deleted_at IS NULL ORDER BY copy_code";
        List<BookCopy> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapCopy(rs));
                }
            }
        } catch (SQLException e) {
            throw new AppException("Loi lay ban sao cua sach: " + e.getMessage(), e);
        }
        return list;
    }

    public BookCopy findCopyById(int copyId) {
        String sql = "SELECT " + COPY_COLS + " FROM book_copies WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, copyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCopy(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim ban sao: " + e.getMessage(), e);
        }
    }

    public BookCopy findCopyById(Connection conn, int copyId) {
        String sql = "SELECT " + COPY_COLS + " FROM book_copies WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, copyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCopy(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim ban sao: " + e.getMessage(), e);
        }
    }

    /** SELECT ... FOR UPDATE: khoa dong ban sao trong transaction muon/tra. */
    public BookCopy findCopyByIdForUpdate(Connection conn, int copyId) {
        String sql = "SELECT " + COPY_COLS + " FROM book_copies WHERE id = ? AND deleted_at IS NULL FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, copyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCopy(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi khoa ban sao: " + e.getMessage(), e);
        }
    }

    public BookCopy findCopyByBarcode(String barcode) {
        String sql = "SELECT " + COPY_COLS + " FROM book_copies WHERE barcode = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barcode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCopy(rs) : null;
            }
        } catch (SQLException e) {
            throw new AppException("Loi tim ban sao theo barcode: " + e.getMessage(), e);
        }
    }

    public int insertCopy(BookCopy copy) {
        try (Connection conn = getConnection()) {
            return insertCopy(conn, copy);
        } catch (SQLException e) {
            throw new AppException("Loi them ban sao: " + e.getMessage(), e);
        }
    }

    public int insertCopy(Connection conn, BookCopy copy) {
        String sql = "INSERT INTO book_copies(copy_code, barcode, book_id, shelf_id, status, condition_note, acquired_date) "
                + "VALUES(?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setString(1, copy.getCopyCode());
            ps.setString(2, copy.getBarcode());
            ps.setInt(3, copy.getBookId());
            setIntOrNull(ps, 4, copy.getShelfId());
            ps.setString(5, copy.getStatus() == null ? "AVAILABLE" : copy.getStatus());
            setStringOrNull(ps, 6, copy.getConditionNote());
            setDateOrNull(ps, 7, copy.getAcquiredDate());
            ps.executeUpdate();
            int id = generatedId(ps);
            copy.setId(id);
            return id;
        } catch (SQLException e) {
            throw new AppException("Loi them ban sao: " + e.getMessage(), e);
        }
    }

    public boolean updateCopy(BookCopy copy) {
        try (Connection conn = getConnection()) {
            return updateCopy(conn, copy);
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat ban sao: " + e.getMessage(), e);
        }
    }

    public boolean updateCopy(Connection conn, BookCopy copy) {
        String sql = "UPDATE book_copies SET copy_code = ?, barcode = ?, book_id = ?, shelf_id = ?, "
                + "status = ?, condition_note = ?, acquired_date = ? WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, copy.getCopyCode());
            ps.setString(2, copy.getBarcode());
            ps.setInt(3, copy.getBookId());
            setIntOrNull(ps, 4, copy.getShelfId());
            ps.setString(5, copy.getStatus());
            setStringOrNull(ps, 6, copy.getConditionNote());
            setDateOrNull(ps, 7, copy.getAcquiredDate());
            ps.setInt(8, copy.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AppException("Loi cap nhat ban sao: " + e.getMessage(), e);
        }
    }

    // ---------------- Map ----------------

    static Book mapBook(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setIsbn(rs.getString("isbn"));
        b.setTitle(rs.getString("title"));
        b.setCategoryId(nullableInt(rs, "category_id"));
        b.setPublisherId(nullableInt(rs, "publisher_id"));
        b.setPublishedYear(nullableInt(rs, "published_year"));
        b.setLanguage(rs.getString("language"));
        b.setPages(nullableInt(rs, "pages"));
        b.setDescription(rs.getString("description"));
        b.setCoverImage(rs.getString("cover_image"));
        b.setTotalCopies(rs.getInt("total_copies"));
        b.setAvailableCopies(rs.getInt("available_copies"));
        b.setStatus(rs.getString("status"));
        b.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        b.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        b.setDeletedAt(toLocalDateTime(rs.getTimestamp("deleted_at")));
        return b;
    }

    static BookDto mapBookDto(ResultSet rs) throws SQLException {
        Book book = mapBook(rs);
        BookDto dto = new BookDto();
        dto.setBook(book);
        try {
            dto.setCategoryName(rs.getString("category_name"));
        } catch (SQLException ignored) {
        }
        try {
            dto.setPublisherName(rs.getString("publisher_name"));
        } catch (SQLException ignored) {
        }
        String authors = null;
        try {
            authors = rs.getString("author_names");
        } catch (SQLException ignored) {
        }
        dto.setAuthorNames(authors == null || authors.isBlank()
                ? new ArrayList<>()
                : new ArrayList<>(Arrays.asList(authors.split(", "))));
        dto.setAvailableCopies(book.getAvailableCopies());
        return dto;
    }

    static BookCopy mapCopy(ResultSet rs) throws SQLException {
        BookCopy c = new BookCopy();
        c.setId(rs.getInt("id"));
        c.setCopyCode(rs.getString("copy_code"));
        c.setBarcode(rs.getString("barcode"));
        c.setBookId(rs.getInt("book_id"));
        c.setShelfId(nullableInt(rs, "shelf_id"));
        c.setStatus(rs.getString("status"));
        c.setConditionNote(rs.getString("condition_note"));
        c.setAcquiredDate(toLocalDate(rs.getDate("acquired_date")));
        c.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        c.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        c.setDeletedAt(toLocalDateTime(rs.getTimestamp("deleted_at")));
        return c;
    }
}
