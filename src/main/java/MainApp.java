import java.util.ArrayList;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {
    private static final String FILE_NAME = "input.txt";
    private static final String[] TYPES = {"Працівник", "Працівник за контрактом",
            "Штатний працівник", "Стажер", "Керівник команди"};
    private static final String[][] EXTRA_LABELS = {
            {},
            {"Строк контракту (міс.):", "Компанія-замовник:"},
            {"Днів відпустки:", "Річна премія:"},
            {"Строк контракту (міс.):", "Компанія-замовник:", "Університет:", "Стипендія:"},
            {"Днів відпустки:", "Річна премія:", "Кількість підлеглих:", "Надбавка за підлеглого:"}
    };

    private Company company;
    private final ObservableList<String> shortList = FXCollections.observableArrayList();

    private ComboBox<String> typeBox;
    private ComboBox<String> positionBox;
    private TextField nameField;
    private TextField salaryField;
    private TextField experienceField;
    private TextField ageField;
    private TextField emailField;
    private TextField quantityField;
    private final Label[] extraLabels = new Label[4];
    private final TextField[] extraFields = new TextField[4];
    private Label addStatus;

    private ListView<String> listView;
    private TextField uuidField;
    private TextArea resultArea;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        company = FileManager.loadCompany(FILE_NAME);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setLeft(createAddForm());
        root.setCenter(createListBlock());
        root.setBottom(createSearchBlock());

        refreshList();

        stage.setTitle("Компанія - пошук працівника за UUID");
        stage.setScene(new Scene(root, 1000, 650));
        stage.show();
    }

    private VBox createAddForm() {
        typeBox = new ComboBox<>(FXCollections.observableArrayList(TYPES));
        typeBox.getSelectionModel().select(0);
        typeBox.setOnAction(event -> updateExtraFields());

        ArrayList<String> positionTitles = new ArrayList<>();
        for (Position position : Position.values()) {
            positionTitles.add(position.getTitle());
        }
        positionBox = new ComboBox<>(FXCollections.observableArrayList(positionTitles));
        positionBox.getSelectionModel().select(0);

        nameField = new TextField();
        salaryField = new TextField();
        experienceField = new TextField();
        ageField = new TextField();
        emailField = new TextField();
        quantityField = new TextField("1");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(6);
        form.addRow(0, new Label("Тип:"), typeBox);
        form.addRow(1, new Label("ПІБ:"), nameField);
        form.addRow(2, new Label("Посада:"), positionBox);
        form.addRow(3, new Label("Зарплата:"), salaryField);
        form.addRow(4, new Label("Стаж (років):"), experienceField);
        form.addRow(5, new Label("Вік:"), ageField);
        form.addRow(6, new Label("Email:"), emailField);
        form.addRow(7, new Label("Кількість ставок:"), quantityField);

        for (int i = 0; i < extraFields.length; i++) {
            extraLabels[i] = new Label();
            extraFields[i] = new TextField();
            form.addRow(8 + i, extraLabels[i], extraFields[i]);
        }
        updateExtraFields();

        Button addButton = new Button("Додати");
        addButton.setOnAction(event -> addEmployee());

        addStatus = new Label();
        addStatus.setWrapText(true);

        VBox box = new VBox(10, new Label("Новий працівник"), form, addButton, addStatus);
        box.setPadding(new Insets(0, 10, 0, 0));
        box.setPrefWidth(380);
        return box;
    }

    private void updateExtraFields() {
        int type = typeBox.getSelectionModel().getSelectedIndex();
        String[] labels = EXTRA_LABELS[type];

        for (int i = 0; i < extraFields.length; i++) {
            boolean visible = i < labels.length;
            extraLabels[i].setVisible(visible);
            extraFields[i].setVisible(visible);
            extraLabels[i].setText(visible ? labels[i] : "");
            extraFields[i].clear();
        }
    }

    private void addEmployee() {
        try {
            int type = typeBox.getSelectionModel().getSelectedIndex();
            String fullName = nameField.getText();
            Position position = Position.values()[positionBox.getSelectionModel().getSelectedIndex()];
            double salary = parseDouble(salaryField.getText());
            int experience = Integer.parseInt(experienceField.getText().trim());
            int age = Integer.parseInt(ageField.getText().trim());
            String email = emailField.getText();
            int quantity = Integer.parseInt(quantityField.getText().trim());

            Employee employee;

            if (type == 0) {
                employee = new RegularEmployee(fullName, position, salary, experience, age, email);
            } else if (type == 1) {
                employee = new ContractEmployee(fullName, position, salary, experience, age,
                        email, Integer.parseInt(extraFields[0].getText().trim()),
                        extraFields[1].getText());
            } else if (type == 2) {
                employee = new FullTimeEmployee(fullName, position, salary, experience, age,
                        email, Integer.parseInt(extraFields[0].getText().trim()),
                        parseDouble(extraFields[1].getText()));
            } else if (type == 3) {
                employee = new Intern(fullName, position, salary, experience, age, email,
                        Integer.parseInt(extraFields[0].getText().trim()),
                        extraFields[1].getText(), extraFields[2].getText(),
                        parseDouble(extraFields[3].getText()));
            } else {
                employee = new Manager(fullName, position, salary, experience, age, email,
                        Integer.parseInt(extraFields[0].getText().trim()),
                        parseDouble(extraFields[1].getText()),
                        Integer.parseInt(extraFields[2].getText().trim()),
                        parseDouble(extraFields[3].getText()));
            }

            if (company.addNewEmployee(employee, quantity)) {
                addStatus.setText("Додано: " + employee.getShortInfo());
            } else {
                addStatus.setText("Такий працівник уже є. Кількість ставок збільшено на "
                        + quantity);
            }

            refreshList();
        } catch (NumberFormatException e) {
            addStatus.setText("Помилка: числові поля мають містити числа");
        } catch (IllegalArgumentException e) {
            addStatus.setText("Помилка: " + e.getMessage());
        }
    }

    private static double parseDouble(String text) {
        return Double.parseDouble(text.trim().replace(',', '.'));
    }

    private VBox createListBlock() {
        listView = new ListView<>(shortList);

        listView.getSelectionModel().selectedIndexProperty().addListener(
                (observable, oldValue, newValue) -> {
                    int index = newValue.intValue();
                    ArrayList<Employee> employees = company.getEmployees();

                    if (index >= 0 && index < employees.size()) {
                        uuidField.setText(employees.get(index).getUuid().toString());
                    }
                });

        return new VBox(10, new Label("Усі працівники (коротко)"), listView);
    }

    private void refreshList() {
        shortList.clear();

        for (Employee employee : company.getEmployees()) {
            shortList.add(employee.getShortInfo());
        }
    }

    private VBox createSearchBlock() {
        uuidField = new TextField();
        uuidField.setPromptText("Введіть UUID або клацніть працівника у списку");
        uuidField.setPrefWidth(420);

        Button findButton = new Button("Знайти");
        findButton.setOnAction(event -> findByUuid());

        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setPrefRowCount(4);

        HBox line = new HBox(10, new Label("UUID:"), uuidField, findButton);
        VBox box = new VBox(10, line, resultArea);
        box.setPadding(new Insets(10, 0, 0, 0));
        return box;
    }

    private void findByUuid() {
        try {
            Employee found = company.findByUuid(uuidField.getText());

            if (found == null) {
                resultArea.setText("Об'єкт з таким UUID не знайдено");
            } else {
                resultArea.setText(found.getTypeName() + "\n" + found
                        + "\nКількість ставок: " + company.getQuantity(found)
                        + "\nРічний дохід: " + found.calculateAnnualIncome());
            }
        } catch (IllegalArgumentException e) {
            resultArea.setText("Помилка: " + e.getMessage());
        }
    }
}