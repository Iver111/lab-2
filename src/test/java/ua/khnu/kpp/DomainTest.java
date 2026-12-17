package ua.khnu.kpp;

import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class DomainTest {
    private final VariantPolicy policy = new VariantPolicy();

   @Test
void variantPolicyMatchesAll224InputCombinations() {
    int cases = 0;

    for (int units = 0; units < 8; units++) {
        for (int defects = 0; defects < 14; defects++) {
            for (boolean approved : new boolean[]{false, true}) {
                boolean expected =
                        units >= 3 && defects <= 2 && approved;

                assertEquals(
                        expected,
                        policy.allows(units, defects, approved),
                        "units=" + units
                                + ", defects=" + defects
                                + ", approved=" + approved
                );
                cases++;
            }
        }
    }

    assertEquals(224, cases);
}

    @Test
    void rejectsCourseWithoutEditorApproval() {
        assertFalse(policy.allows(3, 0, false));
    }

    @Test
    void rejectsFewerThanThreeLessons() {
        assertFalse(policy.allows(2, 0, true));
    }

    @Test
    void rejectsMoreThanTwoDefects() {
        assertFalse(policy.allows(3, 3, true));
    }

    @Test
    void rejectsNegativeDefectCount() {
        assertFalse(policy.allows(3, -1, true));
    }
    @Test
void userRejectsInvalidData() {
    assertThrows(IllegalArgumentException.class, () -> new User(0, "Оля"));
    assertThrows(IllegalArgumentException.class, () -> new User(1, " "));
    assertThrows(IllegalArgumentException.class, () -> new User(1, null));
}

@Test
void usersAreEqualByIdOnly() {
    User first = new User(1, "Оля");
    User sameId = new User(1, "Іра");
    User otherId = new User(2, "Оля");

    assertEquals(first, sameId);
    assertEquals(first.hashCode(), sameId.hashCode());
    assertNotEquals(first, otherId);
    assertEquals(1, first.id());
    assertEquals("Оля", first.name());
}
@Test
void projectRejectsInvalidData() {
    User owner = new User(1, "Оля");

    assertThrows(IllegalArgumentException.class,
            () -> new Project(0, "Курс", owner));
    assertThrows(IllegalArgumentException.class,
            () -> new Project(1, " ", owner));
    assertThrows(IllegalArgumentException.class,
            () -> new Project(1, "Курс", null));
}

@Test
void projectsAreEqualByIdOnly() {
    User owner = new User(1, "Оля");
    User anotherOwner = new User(2, "Іра");

    Project first = new Project(1, "Курс", owner);
    Project sameId = new Project(1, "Інший курс", anotherOwner);
    Project otherId = new Project(2, "Курс", owner);

    assertEquals(first, sameId);
    assertEquals(first.hashCode(), sameId.hashCode());
    assertNotEquals(first, otherId);
    assertEquals("Курс", first.title());
    assertEquals(owner, first.owner());
}
@Test
void taskStartsNewWithoutAssignee() {
    Task task = newTask();

    assertEquals(Status.NEW, task.status());
    assertNull(task.assignee());
    assertEquals(10, task.id());
    assertEquals("Записати урок", task.title());

    assertThrows(IllegalArgumentException.class,
            () -> new Task(
                    11,
                    "Неправильний строк",
                    task.project(),
                    LocalDate.of(2026, 12, 2),
                    LocalDate.of(2026, 12, 1),
                    policy
            ));
}

@Test
void taskCanBeAssignedAndStartedInOrder() {
    Task task = newTask();
    User first = new User(2, "Редактор");
    User second = new User(3, "Інший редактор");

    assertThrows(IllegalStateException.class, task::start);

    task.assign(first);
    task.assign(second);
    assertEquals(Status.NEW, task.status());
    assertEquals(second, task.assignee());

    task.start();
    assertEquals(Status.ACTIVE, task.status());
    assertThrows(IllegalStateException.class, () -> task.assign(first));
}

@Test
void completionKeepsActiveStateOnFailureAndCanFinishLate() {
    Task task = newTask();
    task.assign(new User(2, "Редактор"));
    task.start();

    assertThrows(IllegalArgumentException.class,
            () -> task.complete(LocalDate.of(2026, 11, 30), 3, 0, true));
    assertEquals(Status.ACTIVE, task.status());

    assertThrows(IllegalStateException.class,
            () -> task.complete(LocalDate.of(2026, 12, 5), 2, 0, true));
    assertEquals(Status.ACTIVE, task.status());

    task.complete(LocalDate.of(2026, 12, 15), 3, 2, true);
    assertEquals(Status.DONE, task.status());
    assertThrows(IllegalStateException.class,
            () -> task.complete(LocalDate.of(2026, 12, 16), 3, 0, true));
}

private Task newTask() {
    User owner = new User(1, "Автор курсу");
    Project project = new Project(1, "Курс відеоуроків", owner);

    return new Task(
            10,
            "Записати урок",
            project,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 10),
            policy
    );
}
}