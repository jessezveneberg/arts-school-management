package ua.artsschool.util;

import ua.artsschool.AppContext;
import ua.artsschool.model.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Завантаження демонстраційних даних для школи мистецтв
 */
public class DataLoader {

    private final AppContext ctx;

    public DataLoader(AppContext ctx) {
        this.ctx = ctx;
    }

    public void loadDemoData() {
        System.out.println("\n━━━━ Завантаження демонстраційних даних ━━━━");

        // ─── Викладачі ────────────────────────────────────────
        Teacher paintingTeacher = ctx.teacherService.registerTeacher(
                "Олена", "Коваленко", "+380501112233", "kovalenko@art.ua",
                Arrays.asList(ArtDiscipline.PAINTING, ArtDiscipline.DRAWING));

        Teacher musicTeacher = ctx.teacherService.registerTeacher(
                "Ігор", "Петренко", "+380502223344", "petrenko@art.ua",
                Arrays.asList(ArtDiscipline.MUSIC_PIANO, ArtDiscipline.MUSIC_VIOLIN));

        Teacher danceTeacher = ctx.teacherService.registerTeacher(
                "Марія", "Сидоренко", "+380503334455", "sydorenko@art.ua",
                Arrays.asList(ArtDiscipline.DANCE_BALLET, ArtDiscipline.CHOREOGRAPHY));

        Teacher ceramicsTeacher = ctx.teacherService.registerTeacher(
                "Василь", "Мороз", "+380504445566", "moroz@art.ua",
                Arrays.asList(ArtDiscipline.CERAMICS, ArtDiscipline.SCULPTURE));

        // ─── Групи ────────────────────────────────────────────
        Group paintingJunior = ctx.groupService.createGroup(
                "Живопис молодший", ArtDiscipline.PAINTING,
                paintingTeacher.getId(), 4, 8,
                "Пн,Ср 15:00-16:30", "7-10 років", "Кімната 101");

        Group paintingSenior = ctx.groupService.createGroup(
                "Живопис старший", ArtDiscipline.PAINTING,
                paintingTeacher.getId(), 5, 10,
                "Вт,Чт 16:00-17:30", "11-16 років", "Кімната 101");

        Group pianoGroup = ctx.groupService.createGroup(
                "Фортепіано початковий", ArtDiscipline.MUSIC_PIANO,
                musicTeacher.getId(), 3, 6,
                "Пн,Ср,Пт 14:00-15:00", "6-9 років", "Зал 201");

        Group violinGroup = ctx.groupService.createGroup(
                "Скрипка", ArtDiscipline.MUSIC_VIOLIN,
                musicTeacher.getId(), 4, 8,
                "Вт,Чт,Сб 15:00-16:00", "8-14 років", "Зал 202");

        Group balletGroup = ctx.groupService.createGroup(
                "Балет початковий", ArtDiscipline.DANCE_BALLET,
                danceTeacher.getId(), 6, 12,
                "Пн,Ср,Пт 17:00-18:30", "6-10 років", "Балетний зал");

        Group ceramicsGroup = ctx.groupService.createGroup(
                "Кераміка", ArtDiscipline.CERAMICS,
                ceramicsTeacher.getId(), 4, 8,
                "Сб,Нд 10:00-12:00", "10-18 років", "Майстерня");

        // ─── Учні ─────────────────────────────────────────────
        List<Student> students = List.of(
                ctx.studentService.registerStudent("Анна", "Іванова", LocalDate.of(2016, 3, 15), "+380671111111", "ivanova@gmail.com"),
                ctx.studentService.registerStudent("Богдан", "Кравченко", LocalDate.of(2015, 7, 22), "+380672222222", null),
                ctx.studentService.registerStudent("Вікторія", "Лисенко", LocalDate.of(2014, 11, 5), "+380673333333", "lysenko@gmail.com"),
                ctx.studentService.registerStudent("Денис", "Шевченко", LocalDate.of(2013, 4, 18), "+380674444444", null),
                ctx.studentService.registerStudent("Єва", "Бойко", LocalDate.of(2016, 9, 30), "+380675555555", "boyko@gmail.com"),
                ctx.studentService.registerStudent("Захар", "Ткаченко", LocalDate.of(2012, 2, 14), "+380676666666", null),
                ctx.studentService.registerStudent("Ірина", "Мельник", LocalDate.of(2015, 6, 25), "+380677777777", "melnyk@gmail.com"),
                ctx.studentService.registerStudent("Костянтин", "Олексієнко", LocalDate.of(2014, 8, 10), "+380678888888", null),
                ctx.studentService.registerStudent("Лариса", "Поліщук", LocalDate.of(2013, 12, 3), "+380679999999", "polishchuk@gmail.com"),
                ctx.studentService.registerStudent("Максим", "Гриценко", LocalDate.of(2016, 5, 17), "+380670000000", null),
                ctx.studentService.registerStudent("Надія", "Романенко", LocalDate.of(2011, 1, 28), "+380661111111", "romanenko@gmail.com"),
                ctx.studentService.registerStudent("Олег", "Бондаренко", LocalDate.of(2012, 10, 9), "+380662222222", null),
                ctx.studentService.registerStudent("Поліна", "Зінченко", LocalDate.of(2015, 3, 21), "+380663333333", "zinchenko@gmail.com"),
                ctx.studentService.registerStudent("Роман", "Харченко", LocalDate.of(2014, 7, 6), "+380664444444", null),
                ctx.studentService.registerStudent("Світлана", "Дяченко", LocalDate.of(2013, 11, 15), "+380665555555", "diachenko@gmail.com"),
                ctx.studentService.registerStudent("Тарас", "Кузьменко", LocalDate.of(2016, 4, 28), "+380666666666", null),
                ctx.studentService.registerStudent("Уляна", "Павленко", LocalDate.of(2012, 8, 13), "+380667777777", "pavlenko@gmail.com"),
                ctx.studentService.registerStudent("Федір", "Гончаренко", LocalDate.of(2011, 2, 20), "+380668888888", null)
        );

        System.out.println("\n━━━━ Зарахування учнів ━━━━");

        // Заповнення живопис молодший (6 з 8 місць — майже повна)
        ctx.groupService.enrollStudent(students.get(0).getId(), paintingJunior.getId());
        ctx.groupService.enrollStudent(students.get(1).getId(), paintingJunior.getId());
        ctx.groupService.enrollStudent(students.get(4).getId(), paintingJunior.getId());
        ctx.groupService.enrollStudent(students.get(9).getId(), paintingJunior.getId());
        ctx.groupService.enrollStudent(students.get(15).getId(), paintingJunior.getId());
        ctx.groupService.enrollStudent(students.get(2).getId(), paintingJunior.getId());
        ctx.groupService.enrollStudent(students.get(3).getId(), paintingJunior.getId());
        ctx.groupService.enrollStudent(students.get(5).getId(), paintingJunior.getId()); // Заповнена!

        // Живопис старший (3 учні — недоукомплектована)
        ctx.groupService.enrollStudent(students.get(6).getId(), paintingSenior.getId());
        ctx.groupService.enrollStudent(students.get(7).getId(), paintingSenior.getId());
        ctx.groupService.enrollStudent(students.get(8).getId(), paintingSenior.getId());

        // Фортепіано (4 з 6 — нормальна)
        ctx.groupService.enrollStudent(students.get(0).getId(), pianoGroup.getId());
        ctx.groupService.enrollStudent(students.get(10).getId(), pianoGroup.getId());
        ctx.groupService.enrollStudent(students.get(11).getId(), pianoGroup.getId());
        ctx.groupService.enrollStudent(students.get(12).getId(), pianoGroup.getId());

        // Скрипка (2 учні — недоукомплектована)
        ctx.groupService.enrollStudent(students.get(13).getId(), violinGroup.getId());
        ctx.groupService.enrollStudent(students.get(14).getId(), violinGroup.getId());

        // Балет (7 з 12 — нормальна)
        ctx.groupService.enrollStudent(students.get(0).getId(), balletGroup.getId());
        ctx.groupService.enrollStudent(students.get(4).getId(), balletGroup.getId());
        ctx.groupService.enrollStudent(students.get(9).getId(), balletGroup.getId());
        ctx.groupService.enrollStudent(students.get(15).getId(), balletGroup.getId());
        ctx.groupService.enrollStudent(students.get(1).getId(), balletGroup.getId());
        ctx.groupService.enrollStudent(students.get(2).getId(), balletGroup.getId());
        ctx.groupService.enrollStudent(students.get(3).getId(), balletGroup.getId());

        // Кераміка (0 учнів — на наборі)
        // Залишається порожньою для демонстрації

        System.out.println("\n━━━━ Демонстраційні дані завантажено ━━━━\n");
    }
}
