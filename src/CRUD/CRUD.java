package CRUD;

import java.sql.SQLException;
import java.util.ArrayList;

public interface CRUD<T> {
    public ArrayList<T> requestAll() throws SQLException;
    public T requestById(long id) throws SQLException;
    public long create(T model) throws SQLException;
    public int update(T object) throws SQLException;
    public boolean delete(long id) throws SQLException;
}
