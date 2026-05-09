package cn.edu.zjut.repository;

import cn.edu.zjut.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
    /**
     * 根据公司和角色查询用户（用于通知HR）
     */
    @Query("SELECT u FROM User u WHERE u.companyName = :companyName AND u.role = :role")
    List<User> findByCompanyNameAndRole(@Param("companyName") String companyName,
                                        @Param("role") String role);
    @Query("SELECT u FROM User u WHERE u.companyName = :companyName AND u.realName = :realName")
    Optional<User> findByCompanyNameAndRealName(
            @Param("companyName") String companyName,
            @Param("realName") String realName
    );
    /**
     * 根据多个ID查询用户（批量通知用）
     */
    @Query("SELECT u FROM User u WHERE u.id IN :userIds")
    List<User> findAllByIdIn(@Param("userIds") List<Long> userIds);
}