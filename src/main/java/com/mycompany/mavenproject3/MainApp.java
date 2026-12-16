package com.mycompany.mavenproject3;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    private Stage stage;
    private AuthService authService;
    private ProjectController projectController;
    private ModuleService moduleService;
    private ReportService reportService;
    private SettingsService settingsService;
    private TestRunService testRunService;
    private DashboardService dashboardService;
    private GlobalSearchService globalSearchService;
    private NotificationService notificationService;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        this.stage.setResizable(true);
        initializeServices();
        showLogin();
    }

    private void initializeServices() {
        authService = new AuthService(new JdbcUserRepository());

        ProjectService projectService = new ProjectServiceImpl(new JdbcProjectRepository());
        projectController = new ProjectController(projectService);

        moduleService = new ModuleService(new JdbcModuleRepository());
        reportService = new ReportService(new JdbcReportRepository());
        settingsService = new SettingsService(new JdbcSettingsRepository());
        testRunService = new TestRunService(new JdbcTestRunRepository());
        dashboardService = new DashboardService(new JdbcDashboardRepository());
        globalSearchService = new GlobalSearchService(new JdbcGlobalSearchRepository());
        notificationService = new NotificationService(new JdbcNotificationRepository());
    }

    private void showLogin() {
        LoginView login = new LoginView(authService);
        Scene scene = new Scene(new StackPane(login.build(this::openWorkspace)));

        stage.setTitle("TESTFORGE - Login");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private void openWorkspace(User user) {
        AppSession.login(user);

        StackPane contentHost = new StackPane();
        Navigator navigator = new Navigator(contentHost);

        navigator.register(
                Route.HOME,
                () -> new UnifiedDashboardView(projectController, dashboardService, navigator).build()
        );
        navigator.register(Route.PROJECTS, () -> new ProjectsView(projectController).build());
        navigator.register(Route.REQUIREMENTS, () -> new ModuleTableView(Route.REQUIREMENTS, moduleService).build());
        navigator.register(Route.TEST_SUITES, () -> new ModuleTableView(Route.TEST_SUITES, moduleService).build());
        navigator.register(Route.TEST_CASES, () -> new ModuleTableView(Route.TEST_CASES, moduleService).build());
        navigator.register(Route.TEST_RUNS, () -> new TestRunsView(moduleService, testRunService).build());
        navigator.register(Route.DEFECTS, () -> new ModuleTableView(Route.DEFECTS, moduleService).build());
        navigator.register(Route.REPORTS, () -> new ReportsView(reportService).build());
        navigator.register(Route.TEAM, () -> new ModuleTableView(Route.TEAM, moduleService).build());
        navigator.register(Route.SETTINGS, () -> new SettingsView(settingsService).build());

        MainLayout layout = new MainLayout(
                navigator,
                this::logout,
                globalSearchService,
                notificationService
        );
        Scene scene = new Scene(new StackPane(layout.build()));

        stage.setTitle("TESTFORGE - Test Management System");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();

        navigator.navigateTo(Route.HOME);
    }

    private void logout() {
        AppSession.logout();
        showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
