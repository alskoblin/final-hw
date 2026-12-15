package ru.mts.itmo.finalwork;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("assignment")
class UiStudentTest {
    @Test @Tag("ui") @DisplayName("UI01: В реальном Chromium создайте заказ из 3 единиц: успех, сумма 2700 и NEW. Затем отмените его и проверьте CANCELLED.")
    @Tag("smoke")
    void UI01_createAndCancelInBrowser() throws Exception {
        try (var t = new TestSupport()) {
            var page = t.page();
            page.getByLabel("Название заказа").fill("Книга");
            page.getByLabel("Количество").fill("3");
            page.getByText("Создать заказ").click();
            assertThat(page.locator("#message")).hasText("Заказ создан");
            var row = page.locator("#orders tr");
            assertThat(row.locator("td")).hasCount(5);
            assertThat(row.locator("td").nth(2)).hasText("2700");
            assertThat(row.locator("td").nth(3)).hasText("NEW");
            row.getByText("Подробнее").click();
            assertThat(page.locator("#details")).containsText("Книга");
            row.getByText("Отменить").click();
            assertThat(row.locator("td").nth(3)).hasText("CANCELLED");
        }
    }

    @Test @Tag("ui") @DisplayName("UI02: Отправьте пустое название. Форма имеет novalidate: запрос доходит до API. Проверьте текст серверной ошибки и отсутствие строки.")
    void UI02_showServerValidationError() throws Exception {
        try (var t = new TestSupport()) {
            var page = t.page();
            var response = page.waitForResponse(r -> r.url().endsWith("/api/orders")
                    && r.request().method().equals("POST"), () -> page.getByText("Создать заказ").click());
            assertEquals(400, response.status());
            var error = App.JSON.readTree(response.text());
            assertEquals("VALIDATION", error.required("code").textValue());
            assertThat(page.locator("#message")).hasText("Название: от 1 до 80 символов после удаления пробелов по краям");
            assertThat(page.locator("#orders tr")).hasCount(0);
        }
    }

}
