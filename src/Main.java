import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main {
    private static LocalDateTime startCzas = null;
    private static final String PLIK = "sesje.txt";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean dzialanie = true;

        while (dzialanie) {
            wyswietlMenu();

            try {
                String wybor = scanner.nextLine();

                switch (wybor) {
                    case "1":
                        rozpocznijSesje();
                        break;
                    case "2":
                        zakonczSesje();
                        break;
                    case "3":
                        pokazHistorie();
                        break;
                    case "4":
                        System.out.println("Do widzenia!");
                        dzialanie = false;
                        break;
                    default:
                        System.out.println("Nieprawidłowy wybór! Wybierz 1-4.");
                }
            } catch (IllegalStateException e) {
                System.out.println("Błąd: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Wystąpił błąd: " + e.getMessage());
            } finally {
                if (dzialanie) {
                    System.out.println("Operacja zakończona.\n");
                }
            }
        }

        scanner.close();
    }

    private static void wyswietlMenu() {
        System.out.println("1. Rozpocznij nową sesję");
        System.out.println("2. Zakończ sesję");
        System.out.println("3. Pokaż historię sesji");
        System.out.println("4. Wyjdź");
        System.out.print("Wybierz opcję: ");
    }

    private static void rozpocznijSesje() {
        if (startCzas != null) {
            throw new IllegalStateException("Sesja już trwa! Najpierw zakończ bieżącą sesję.");
        }

        startCzas = LocalDateTime.now();
        System.out.println("Sesja rozpoczęta o: " + startCzas.format(FORMAT));
    }

    private static void zakonczSesje() {
        if (startCzas == null) {
            throw new IllegalStateException("Nie rozpoczęto żadnej sesji! Najpierw rozpocznij sesję.");
        }

        LocalDateTime koniecCzas = LocalDateTime.now();
        long minuty = Duration.between(startCzas, koniecCzas).toMinutes();

        try (FileWriter writer = new FileWriter(PLIK, true)) {
            String wpis = "[" + startCzas.format(FORMAT) + "] Sesja trwała: " + minuty + " minut\n";
            writer.write(wpis);
            System.out.println("Sesja zakończona! Trwała: " + minuty + " minut");
        } catch (IOException e) {
            System.out.println("Błąd zapisu do pliku: " + e.getMessage());
        }

        startCzas = null;
    }

    private static void pokazHistorie() {
        File plik = new File(PLIK);

        if (!plik.exists()) {
            try {
                plik.createNewFile();
                System.out.println("Brak zapisanych sesji.");
                return;
            } catch (IOException e) {
                System.out.println("Błąd tworzenia pliku: " + e.getMessage());
                return;
            }
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(PLIK))) {
            String linia;
            boolean jestHistoria = false;

            while ((linia = reader.readLine()) != null) {
                System.out.println(linia);
                jestHistoria = true;
            }

            if (!jestHistoria) {
                System.out.println("Brak zapisanych sesji.");
            }
        } catch (IOException e) {
            System.out.println("Błąd odczytu pliku: " + e.getMessage());
        }
    }
}