import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LockerRoom room = null;

        // first line: number of lockers, second line: their sizes
        while (room == null && scanner.hasNextLine()) {
            try {
                int n = Integer.parseInt(scanner.nextLine().trim());
                LockerRoom newRoom = new LockerRoom(n);
                String[] sizes = scanner.nextLine().trim().split("\\s+");
                if (sizes.length != n) {
                    System.out.println("Error: expected " + n + " sizes");
                    continue;
                }
                boolean ok = true;
                for (String size : sizes) {
                    try {
                        newRoom.addLocker(Integer.parseInt(size));
                    } catch (NumberFormatException e) {
                        System.out.println("Error: not a number: " + size);
                        ok = false;
                    } catch (IllegalArgumentException e) {
                        System.out.println("Error: " + e.getMessage());
                        ok = false;
                    }
                }
                room = newRoom;
                if (ok) {
                    System.out.print(room.status());
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: not a number");
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        while (room != null && scanner.hasNextLine()) {
            String[] words = scanner.nextLine().trim().split("\\s+");
            try {
                if (words[0].equals("put") && words.length == 3) {
                    put(room, words[1], Integer.parseInt(words[2]));
                } else if (words[0].equals("take") && words.length == 2) {
                    Locker locker = room.take(words[1]);
                    System.out.println(words[1] + " took the bag from locker " + locker.getNumber());
                } else if (words[0].equals("where") && words.length == 2) {
                    System.out.println(words[1] + ": locker " + room.where(words[1]).getNumber());
                } else if (words[0].equals("status") && words.length == 1) {
                    System.out.print(room.status());
                } else if (words[0].equals("report") && words.length == 1) {
                    System.out.print(room.report());
                } else if (words[0].equals("day") && words.length == 2) {
                    day(words[1]);
                } else if (words[0].equals("exit")) {
                    break;
                } else {
                    System.out.println("Error: unknown command");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: the bag size must be a number");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void put(LockerRoom room, String name, int bagSize) {
        try {
            Locker locker = room.put(new Student(name, bagSize));
            System.out.println(name + " -> locker " + locker.getNumber() + " (" + locker.getSize() + " l)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Task 4
    private static void day(String barcode) {
        if (!barcode.matches("[0-9]{6}")) {
            System.out.println("Error: a barcode must have 6 digits");
            return;
        }
        LockerRoom room = new LockerRoom(6);
        int[] sizes = {10, 20, 20, 30, 50, 80};
        for (int size : sizes) {
            room.addLocker(size);
        }
        for (int i = 0; i < 6; i++) {
            put(room, "S" + (i + 1), (barcode.charAt(i) - '0' + 1) * 5);
        }
        String[] leaving = {"S2", "S5"};
        for (String name : leaving) {
            try {
                Locker locker = room.take(name);
                System.out.println(name + " took the bag from locker " + locker.getNumber());
            } catch (IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        put(room, "S7", 40);
        put(room, "S8", 15);
        System.out.print(room.report());
    }
}
