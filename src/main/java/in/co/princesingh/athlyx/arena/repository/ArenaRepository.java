package in.co.princesingh.athlyx.arena.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.co.princesingh.athlyx.logs.entities.Log;

public interface ArenaRepository extends JpaRepository<Log, Long> {

    @Query("""
        SELECT l
        FROM Log l
        WHERE
            l.status = 'Posted'
        AND
        (
            l.user.username = :username

            OR

          
            l.visibility = 'PUBLIC'

            OR

            
            (
                l.visibility = 'FOLLOWERS'
                AND EXISTS (
                    SELECT 1
                    FROM UserFollow uf
                    WHERE uf.follower.username = :username
                    AND uf.following = l.user
                )
            )
        )

        ORDER BY

        CASE

            
            WHEN EXISTS (
                SELECT 1
                FROM UserFollow uf
                WHERE uf.follower.username = :username
                AND uf.following = l.user
            ) THEN 0

            
            WHEN l.user.username = :username THEN 1

           
            ELSE 2

        END,

        l.createdAt DESC
    """)
    Page<Log> getArenaFeed(
            @Param("username") String username,
            Pageable pageable
    );

}