import java.sql.SQLException;
import java.util.List;

public interface BookDAO {
    void add(Book book) throws SQLException;
    void update(Book book) throws SQLException;
    void delete(int id) throws SQLException;
    
    
    List<Book> findLowStock(int level) throws SQLException;
    List<Book> search(String keyword, String category) throws SQLException;
}
