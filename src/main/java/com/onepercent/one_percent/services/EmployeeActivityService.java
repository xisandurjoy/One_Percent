package com.onepercent.one_percent.services;

import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeActivityService extends BaseService {

    public List<String> recentForEmployee(int employeeId, int limit){
        final String sql = """
            SELECT details FROM activities
            WHERE entity_type='EMPLOYEE' AND entity_id=?
            ORDER BY created_at DESC
            LIMIT ?
        """;
        List<String> out = new ArrayList<>();
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, employeeId);
            ps.setInt(2, Math.max(1, limit));
            try (ResultSet rs=ps.executeQuery()){
                while (rs.next()) out.add("• " + rs.getString("details"));
            }
        } catch (SQLException ignored){}
        return out;
    }
}