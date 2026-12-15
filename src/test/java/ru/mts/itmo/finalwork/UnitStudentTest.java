package ru.mts.itmo.finalwork;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("assignment")
class UnitStudentTest {
    @Test @Tag("unit") @DisplayName("UT01: Проверьте цену одной единицы: 1000 рублей.")
    void UT01_oneItemPrice() throws Exception {
        assertEquals(1000, OrderService.totalRub(1));
    }

    @Test @Tag("unit") @DisplayName("UT02: Проверьте обе стороны границы скидки: количество 2 и 3. Один сценарий, даже при параметризации.")
    @Tag("smoke")
    void UT02_discountBoundary() throws Exception {
        assertEquals(2000, OrderService.totalRub(2));
        assertEquals(2700, OrderService.totalRub(3));
    }

    @Test @Tag("unit") @DisplayName("UT03: Создайте Mockito mock OrderRepository. При количестве 0 ждите IllegalArgumentException и отсутствие обращений к репозиторию.")
    void UT03_invalidQuantityDoesNotWrite() throws Exception {
        var repository = mock(OrderRepository.class);
        var service = new OrderService(repository);
        assertThrows(IllegalArgumentException.class, () -> service.create("alice", "Книга", 0));
        verifyNoInteractions(repository);
    }

}
