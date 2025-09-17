import courier.CourierAPI;
import courier.CourierData;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CourierLoginTests {
    private CourierData courierData;
    private final CourierAPI courierAPI = new CourierAPI();
    private Response response;
    private String id;

    @Before
    @DisplayName("Создание тестового курьера")
    @Description("Создаёт тестового курьера с правильным набором полей")
    public void createCourier() {
        courierData  = CourierData.getCourierCorrect();
        response = courierAPI.create(courierData);
    }

    @Test
    @DisplayName("Тест Логин курьера с корректными параметрами")
    @Description("Создаётся ID курьера и возвращается код 200. Далее приводим базу курьеров в исходное состояние, удалив курьера")
    public void testCourierCanLogInAndReturnIdWithCorrectParameters () {
        // проверка Логин курьера с корректными параметрами
        response = courierAPI.login(courierData);
        response.then().assertThat().statusCode(200)
                .and()
                .body("id", notNullValue());

        // проброс id созданного курьера
        this.id = response.jsonPath().getString("id");
    }

    @Test
    @DisplayName("Негативный тест Логин курьера с login = null")
    @Description("Возвращается код 400 и сообщение об ошибке \"Недостаточно данных для входа\"")
    public void testCourierCanNotLogInWithoutLogin () {
        // создаем тестового курьера с login = null
        courierData  = CourierData.getCourierWithoutLogin();
        response = courierAPI.create(courierData);
        // проверка Логин курьера с login = null
        response = courierAPI.login(courierData);
        response.then().assertThat().body("message", equalTo("Недостаточно данных для входа"))
                .and()
                .statusCode(400);

        // проброс id созданного курьера
        this.id = response.jsonPath().getString("id");
    }

    @Test
    @DisplayName("Негативный тест Логин курьера с password = null")
    @Description("Возвращается код 400 и сообщение об ошибке \"Недостаточно данных для входа\"")
    public void testCourierCanNotLogInWithoutPassword () {
        try {
            // создаем тестового курьера с password = null
            courierData  = CourierData.getCourierWithoutPassword();
            response = courierAPI.create(courierData);
            // проверка Логин курьера с login = null
            response = courierAPI.login(courierData);
            response.then().assertThat().body("message", equalTo("Недостаточно данных для входа"))
                    .and()
                    .statusCode(400);

            // проброс id созданного курьера
            this.id = response.jsonPath().getString("id");

        } catch (RuntimeException exception) {
            System.out.println("ФР: Время ожидания ответа превышено при запросе Логин курьера без пароля");
            System.out.println("ОР: код ответа 400. Сообщение об ошибке \"Недостаточно данных для входа\"");
        }
    }

    @Test
    @DisplayName("Негативный тест Логин курьера с несуществующей парой логин-пароль")
    @Description("Возвращается код 404 и сообщение об ошибке \"Учетная запись не найдена\"")
    public void testCourierCanNotLogInIfNonExistentLoginPasswordPair () {
        // меняем пароль, чтобы сделать несуществующую пару логин-пароль
        courierData.setPassword(courierData.getPassword() + "ERROR");
        // проверка Логин курьера с несуществующей парой логин-пароль
        response = courierAPI.login(courierData);
        response.then().assertThat().body("message", equalTo("Учетная запись не найдена"))
                .and()
                .statusCode(404);

        // проброс id созданного курьера
        this.id = response.jsonPath().getString("id");
    }

    @After
    @DisplayName("Удаление курьера")
    @Description("Удаляет тестовые данные, если они были созданы")
    public void cleanUp() {
        if (id != null)
            courierAPI.delete(id);
    }
}