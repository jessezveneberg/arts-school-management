package ua.artsschool;

import ua.artsschool.ui.ConsoleUI;
import ua.artsschool.util.DataLoader;

/**
 * Точка входу — Сервіс управління школою мистецтв
 *
 * Запуск через IntelliJ IDEA:
 *   Run → Run 'Main'
 *
 * Або через Maven:
 *   mvn compile exec:java -Dexec.mainClass=ua.artsschool.Main
 */
public class Main {

    public static void main(String[] args) {
        // Ініціалізація контексту застосунку
        AppContext ctx = new AppContext();

        // Перевірка прапора: пропустити демо-дані (для тестів)
        boolean loadDemo = args.length == 0 || !args[0].equals("--no-demo");

        if (loadDemo) {
            // Завантажити демонстраційні дані
            DataLoader loader = new DataLoader(ctx);
            loader.loadDemoData();

            // Показати стартовий дашборд і звіт наповненості
            ctx.reportService.printDashboard();
            ctx.reportService.printCapacityReport();
        }

        // Запуск інтерактивного консольного інтерфейсу
        ConsoleUI ui = new ConsoleUI(ctx);
        ui.run();
    }
}
