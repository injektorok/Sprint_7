import com.google.gson.Gson;
import config.Config;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import order.Order;
import order.OrderAPI;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.List;

import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;

@RunWith(Parameterized.class)
public class OrderCreationTests {

    private Order order;
    private final OrderAPI orderAPI = new OrderAPI();
    private final List<String> checkedColor;

    public OrderCreationTests(List<String> checkedColor) {
        this.checkedColor = checkedColor;
    }

    @Parameterized.Parameters
    public static Object[][] getTestData() {
        return new Object[][]{
                {List.of("BLACK")},
                {List.of("GREY")},
                {List.of("BLACK", "GREY")},
                {List.of()}
        };
    }

    @Before
    public void setUp() {
        // проставляем начальные тестовые данные и сериализуем в класс Order
        RestAssured.baseURI = Config.BASE_URL;
        this.order = new Order
                (RandomStringUtils.randomAlphanumeric(4),
                        RandomStringUtils.randomAlphanumeric(4),
                        RandomStringUtils.randomAlphanumeric(15));
    }

    @Test
    public void creatingOrderAndReturnTrack() {
        // присваиваем полю Цвет значение из массива данных для параметризации
        order.setColor(checkedColor);
        // создаем заказ
        Response response = orderAPI.create(order);
        // проверяем, что заказ создался
        response.then().assertThat().body("track", notNullValue());
        // сравниваем ОР и ФР по статус-коду ответа
        assertEquals(201, response.then().extract().statusCode());
        // после теста приводим БД заказов в исходное состояние
        orderAPI.clean(response);
    }
}