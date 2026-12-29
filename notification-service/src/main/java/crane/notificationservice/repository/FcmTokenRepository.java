package crane.notificationservice.repository;

import crane.notificationservice.entity.FcmToken;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {

    @Query("SELECT f FROM FcmToken f WHERE f.fcmToken = :fcmToken AND f.userId = :userId")
    Optional<FcmToken> findByUserIdAndFcmToken(@Param("userId") Long userId,
                                               @Param("fcmToken") String fcmToken);

    // 기기가 여러 대면 토큰도 여러 건이므로 가장 최근에 등록한 1건만 고른다.
    @Query("SELECT f FROM FcmToken f WHERE f.userId = :userId ORDER BY f.FcmTokenId DESC LIMIT 1")
    Optional<FcmToken> findLatestByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM FcmToken f WHERE f.fcmToken = :fcmToken AND f.userId = :userId")
    int deleteByFcmTokenAndUserId(@Param("userId") Long userId,
                                  @Param("fcmToken") String fcmToken);

    boolean existsByFcmToken(String fcmToken);
}
