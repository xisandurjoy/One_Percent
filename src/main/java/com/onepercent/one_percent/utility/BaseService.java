package com.onepercent.one_percent.utility;

import com.onepercent.one_percent.utility.ConnectionSingleton;
import java.sql.Connection;

public class BaseService {
    public Connection getConnection() {
        return ConnectionSingleton.getInstance().getConnection();
    }
}
