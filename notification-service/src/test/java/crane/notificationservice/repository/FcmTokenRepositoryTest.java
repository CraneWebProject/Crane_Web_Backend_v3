package crane.notificationservice.repository;

import crane.notificationservice.entity.FcmToken;
import crane.notificationservice.service.FcmTokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// 실제 MySQL 이 필요하므로 FCM_TEST_DB_URL 이 있을 때만 실행한다.
@EnabledIfEnvironmentVariable(named = "FCM_TEST_DB_URL", matches = ".+")
@DataJpaTest(properties = {
        "spring.datasource.url=${FCM_TEST_DB_URL}",
        "spring.datasource.username=${FCM_TEST_DB_USER}",
        "spring.datasource.password=${FCM_TEST_DB_PASSWORD}",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(FcmTokenService.class)
class FcmTokenRepositoryTest {

    @Autowired
    FcmTokenRepository fcmTokenRepository;
    @Autowired
    FcmTokenService fcmTokenService;

    @Test
    void deletesOnlyRequestedToken() {
        fcmTokenRepository.save(FcmToken.builder().userId(1L).fcmToken("logout").build());
        fcmTokenRepository.save(FcmToken.builder().userId(2L).fcmToken("other-user").build());

        fcmTokenService.deleteFcmToken(1L, "logout");

        assertFalse(fcmTokenRepository.existsByFcmToken("logout"));
        assertTrue(fcmTokenRepository.existsByFcmToken("other-user"));
    }

    @Test
    void findsMostRecentTokenWhenUserHasSeveral() {
        fcmTokenRepository.save(FcmToken.builder().userId(1L).fcmToken("old").build());
        fcmTokenRepository.save(FcmToken.builder().userId(1L).fcmToken("new").build());
        fcmTokenRepository.save(FcmToken.builder().userId(2L).fcmToken("other-user").build());

        assertEquals("new", fcmTokenService.getLatestFcmToken(1L));
        assertNull(fcmTokenService.getLatestFcmToken(3L));
    }
}
