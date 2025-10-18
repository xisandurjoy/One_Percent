package com.onepercent.one_percent.services;

import com.onepercent.one_percent.models.Notice;
import com.onepercent.one_percent.utility.BaseService;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoticeService extends BaseService {

    public List<Notice> recent(int limit){
        final String sql = "SELECT id,title,body,created_at FROM notices ORDER BY created_at DESC LIMIT ?";
        try (Connection c=getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs=ps.executeQuery()){
                List<Notice> list = new ArrayList<>();
                while (rs.next()){
                    Notice n = new Notice();
                    n.setId(rs.getInt("id"));
                    n.setTitle(rs.getString("title"));
                    n.setBody(rs.getString("body"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    n.setCreatedAt(ts==null? null : ts.toLocalDateTime());
                    list.add(n);
                }
                return list;
            }
        } catch (SQLException ex){
            throw new RuntimeException("NOTICE LIST ERROR: "+ex.getMessage(), ex);
        }
    }
}