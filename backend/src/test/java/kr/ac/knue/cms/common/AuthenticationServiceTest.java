package kr.ac.knue.cms.common;

import kr.ac.knue.cms.common.api.BusinessException;
import kr.ac.knue.cms.common.auth.AuthenticatedSession;
import kr.ac.knue.cms.common.auth.AuthenticationService;
import kr.ac.knue.cms.common.domain.UserRow;
import kr.ac.knue.cms.common.mapper.SessionMapper;
import kr.ac.knue.cms.common.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {
    @Mock
    UserMapper userMapper;

    @Mock
    SessionMapper sessionMapper;

    @InjectMocks
    AuthenticationService authenticationService;

    @Test
    void loginFindsEnabledUserThroughMyBatisMapperAndInsertsSessionSideEffect() {
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000010");
        when(userMapper.findByLoginId("admin")).thenReturn(Optional.of(new UserRow(
                userId,
                "A0001",
                "admin",
                "시스템관리자",
                "교수지원과",
                "관리자",
                "ACTIVE",
                true,
                null,
                OffsetDateTime.parse("2026-07-24T00:00:00Z"),
                "R09"
        )));

        AuthenticatedSession result = authenticationService.login("admin", "secret");

        assertThat(result.sessionId()).isNotNull();
        assertThat(result.expiresAt()).isAfter(OffsetDateTime.now());
        assertThat(result.principal()).containsEntry("loginId", "admin").containsEntry("roles", "R09");
        verify(userMapper).findByLoginId("admin");
        verify(sessionMapper).insert(any(UUID.class), eq(userId), any(OffsetDateTime.class));
    }

    @Test
    void loginRejectsDisabledOrMissingUserWithoutCreatingSession() {
        when(userMapper.findByLoginId("retired")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticationService.login("retired", "secret"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("로그인 정보를 확인해 주세요.");

        verify(userMapper).findByLoginId("retired");
        verifyNoInteractions(sessionMapper);
    }
}
