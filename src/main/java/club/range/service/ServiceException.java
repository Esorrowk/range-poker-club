package club.range.service;

/** Ошибка бизнес-логики с понятным пользователю сообщением. */
public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }
}
