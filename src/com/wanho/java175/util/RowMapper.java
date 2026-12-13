package com.wanho.java175.util;

import java.sql.ResultSet;

public interface RowMapper {
    Object mapper(ResultSet rs) ;
}
