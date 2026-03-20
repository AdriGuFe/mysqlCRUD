package CRUD;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class GenericService<T> implements CRUD<T> {
    protected Connection conn;
    protected Class<T> type;
    protected String tableName;

    public GenericService(Connection conn, Class<T> type, String tableName) {
        this.conn = conn;
        this.type = type;
        this.tableName = tableName;
    }

    private String getColumnName(Field field) {
        String regex = "([a-z])([A-Z]+)";
        String replacement = "$1_$2";
        return field.getName().replaceAll(regex, replacement).toLowerCase();
    }

    private Field[] getValidFields() {
        return type.getDeclaredFields();
    }

    @Override
    public ArrayList<T> requestAll() throws SQLException {
        ArrayList<T> result = new ArrayList<>();
        String sql = "SELECT * FROM " + tableName;
        try (PreparedStatement prepst = conn.prepareStatement(sql);
             ResultSet rs = prepst.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (Exception e) {
            throw new SQLException("Error in requestAll: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public T requestById(long id) throws SQLException {
        T result = null;
        String sql = "SELECT * FROM " + tableName + " WHERE id = ?";
        try (PreparedStatement prepst = conn.prepareStatement(sql)) {
            prepst.setLong(1, id);
            try (ResultSet rs = prepst.executeQuery()) {
                if (rs.next()) {
                    result = mapRow(rs);
                }
            }
        } catch (Exception e) {
            throw new SQLException("Error in requestById: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public long create(T model) throws SQLException {
        Field[] fields = getValidFields();
        StringBuilder columns = new StringBuilder();
        StringBuilder values = new StringBuilder();
        ArrayList<Field> insertFields = new ArrayList<>();

        for (Field field : fields) {
            if (field.getName().equalsIgnoreCase("id")) continue;
            if (columns.length() > 0) {
                columns.append(", ");
                values.append(", ");
            }
            columns.append(getColumnName(field));
            values.append("?");
            insertFields.add(field);
        }

        String sql = "INSERT INTO " + tableName + " (" + columns + ") VALUES (" + values + ")";
        try (PreparedStatement prepst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int index = 1;
            for (Field field : insertFields) {
                field.setAccessible(true);
                Object value = field.get(model);
                prepst.setObject(index++, value);
            }
            int affectedRows = prepst.executeUpdate();
            if (affectedRows == 0) throw new SQLException("Creating record failed, no rows affected.");

            try (ResultSet generatedKeys = prepst.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("Creating record failed, no ID obtained.");
                }
            }
        } catch (Exception e) {
            throw new SQLException("Error in create: " + e.getMessage(), e);
        }
    }

    @Override
    public int update(T object) throws SQLException {
        Field[] fields = getValidFields();
        StringBuilder setClause = new StringBuilder();
        ArrayList<Field> updateFields = new ArrayList<>();
        Field idField = null;

        for (Field field : fields) {
            if (field.getName().equalsIgnoreCase("id")) {
                idField = field;
                continue;
            }
            if (setClause.length() > 0) setClause.append(", ");
            setClause.append(getColumnName(field)).append(" = ?");
            updateFields.add(field);
        }

        if (idField == null) throw new SQLException("No 'id' field found for update.");

        String sql = "UPDATE " + tableName + " SET " + setClause + " WHERE id = ?";
        try (PreparedStatement prepst = conn.prepareStatement(sql)) {
            int index = 1;
            for (Field field : updateFields) {
                field.setAccessible(true);
                Object value = field.get(object);
                prepst.setObject(index++, value);
            }
            idField.setAccessible(true);
            prepst.setObject(index, idField.get(object));
            
            return prepst.executeUpdate();
        } catch (Exception e) {
            throw new SQLException("Error in update: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM " + tableName + " WHERE id = ?";
        try (PreparedStatement prepst = conn.prepareStatement(sql)) {
            prepst.setLong(1, id);
            return prepst.executeUpdate() == 1;
        }
    }

    private T mapRow(ResultSet rs) throws Exception {
        T instance = type.getDeclaredConstructor().newInstance();
        for (Field field : getValidFields()) {
            field.setAccessible(true);
            String colName = getColumnName(field);
            Object value = rs.getObject(colName);
            
            if (value != null) {
                if (field.getType().equals(Long.class) || field.getType().equals(long.class)) {
                    if (value instanceof Number) field.set(instance, ((Number) value).longValue());
                    else field.set(instance, value);
                } else if (field.getType().equals(Integer.class) || field.getType().equals(int.class)) {
                    if (value instanceof Number) field.set(instance, ((Number) value).intValue());
                    else field.set(instance, value);
                } else {
                    field.set(instance, value);
                }
            } else {
                if (!field.getType().isPrimitive()) {
                    field.set(instance, null);
                }
            }
        }
        return instance;
    }
}
