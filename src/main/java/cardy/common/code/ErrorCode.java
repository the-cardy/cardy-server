package cardy.common.code;

import org.slf4j.event.Level;

/**
 * 에러 코드 계약. 도메인 에러 코드는 각 도메인의 {@code domain} 패키지에서 enum으로 구현한다.
 */
public interface ErrorCode extends BaseCode {

    /**
     * 이 에러가 발생했을 때 남길 로그의 레벨.
     */
    Level getLogLevel();
}
