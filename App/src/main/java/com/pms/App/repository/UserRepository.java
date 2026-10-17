package com.pms.App.repository;

import com.pms.App.model.Role;
import com.pms.App.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public class UserRepository
{
    JdbcTemplate template;

    public UserRepository(JdbcTemplate template){
        this.template = template;
    }

    public int saveUser(String name, String email, String password_hash, Role role, boolean email_verified, Instant created_at){
        String sql = "INSERT INTO users (name,email,password_hash,role,email_verified,created_at) VALUES (?,?,?,?,?,?)";

        return template.update(
                sql,
                name,email,password_hash,role.name(),email_verified,created_at
        );
    }

    public boolean userExistsByEmail(String email){
        String sql  = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = template.queryForObject(sql,Integer.class,email);

        return count != null && count > 0;
    }

    public String getPasswordByEmail(String email){
        String sql = "SELECT password_hash FROM users WHERE email = ?";

        String password_hash = template.queryForObject(sql,String.class,email);

        return password_hash;
    }

    public User findByEmail(String email){
        String sql = "SELECT * FROM users WHERE email = ?";

        List<User> users = template.query(sql,(rs,rowNum)->{
            User u = new User();
            u.setUserId(rs.getString("id"));
            u.setName(rs.getString("name"));
            u.setEmail(rs.getString("email"));
            u.setPassword_hash(rs.getString("password_hash"));
            u.setRole(Role.valueOf(rs.getString("role")));
            u.setEmail_verified(rs.getBoolean("email_verified"));

            return u;

        },email);

        return users == null ? null : users.get(0);
    }
}
