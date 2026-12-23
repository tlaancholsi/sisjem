package com.sisjem.dao;

import java.util.List;

public interface CrudDAO<T, ID> {
    boolean tambah(T data) throws Exception;
    boolean ubah(T data) throws Exception;
    boolean hapus(ID id) throws Exception;
    List<T> semua() throws Exception;
}
