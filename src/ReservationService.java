import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReservationService {

    private List<Student> students;
    private List<Equipment> equipmentList;
    private List<Reservation> reservations;

    private DiscountPolicy discountPolicy;

    private int reservationCounter = 1;

    public ReservationService(
            List<Student> students,
            List<Equipment> equipmentList,
            DiscountPolicy discountPolicy) {

        this.students = students;
        this.equipmentList = equipmentList;
        this.discountPolicy = discountPolicy;
        this.reservations = new ArrayList<>();
    }

    public Reservation createReservation(
            String studentId,
            String equipmentId,
            int days) {

        Student student = findStudent(studentId);
        Equipment equipment = findEquipment(equipmentId);

        if (student == null) {
            throw new IllegalArgumentException("Student nie istnieje.");
        }

        if (equipment == null) {
            throw new IllegalArgumentException("Sprzęt nie istnieje.");
        }

        if (!equipment.isAvailable()) {
            throw new IllegalArgumentException("Sprzęt jest niedostępny.");
        }

        if (days < 1 || days > 14) {
            throw new IllegalArgumentException(
                    "Liczba dni musi być z zakresu 1-14."
            );
        }

        String id = String.format("R%03d", reservationCounter++);

        Reservation reservation =
                new Reservation(id, student, equipment, days);

        equipment.setAvailable(false);

        reservations.add(reservation);

        return reservation;
    }

    public void returnEquipment(String reservationId) {

        Reservation reservation = findReservation(reservationId);

        if (reservation == null) {
            throw new IllegalArgumentException(
                    "Nie znaleziono rezerwacji."
            );
        }

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Rezerwacja nie jest aktywna."
            );
        }

        reservation.setStatus(ReservationStatus.RETURNED);

        reservation.getEquipment().setAvailable(true);

        double cost =
                reservation.calculateTotalCost(discountPolicy);

        int points = (int) (cost / 10);

        reservation.getStudent().addPoints(points);

        System.out.println(
                "Student otrzymał " + points +
                        " punktów lojalnościowych."
        );
    }

    public Student findStudent(String id) {
        return students.stream()
                .filter(s -> s.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public Equipment findEquipment(String id) {
        return equipmentList.stream()
                .filter(e -> e.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public Reservation findReservation(String id) {
        return reservations.stream()
                .filter(r -> r.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void printActiveReservations() {

        reservations.stream()
                .filter(r -> r.getStatus()
                        == ReservationStatus.ACTIVE)
                .forEach(r ->
                        System.out.println(r.getDisplayText()));
    }

    public void printReport() {

        double revenue = reservations.stream()
                .filter(r -> r.getStatus()
                        == ReservationStatus.RETURNED)
                .mapToDouble(r ->
                        r.calculateTotalCost(discountPolicy))
                .sum();

        System.out.println("\n--- ZAKOŃCZONE REZERWACJE ---");

        reservations.stream()
                .filter(r -> r.getStatus()
                        == ReservationStatus.RETURNED)
                .forEach(r ->
                        System.out.println(r.getDisplayText()));

        System.out.printf(
                "\nŁączny przychód: %.2f PLN%n",
                revenue
        );

        Student bestStudent =
                students.stream()
                        .max(Comparator.comparingInt(
                                Student::getLoyaltyPoints))
                        .orElse(null);

        if (bestStudent != null) {
            System.out.println(
                    "Najwięcej punktów ma: "
                            + bestStudent.getFullName()
                            + " (" +
                            bestStudent.getLoyaltyPoints()
                            + " pkt)"
            );
        }
    }
}
