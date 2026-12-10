package ie.dbs.gymtrainingmanagement.Member;
import ie.dbs.gymtrainingmanagement.WorkoutPlanItem.WorkoutPlanItemForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class FormValidationTest {
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void init() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    private static Set<String> invalidFields(Object form) {
        return validator.validate(form).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private MemberForm validMember() {
        return new MemberForm("Joao Carniel", "Joao@gmail.com", "+353 85 123 4567",
                LocalDate.of(1995, 5, 20), 1L, null, true);
    }

    @Test
    void validMemberFormTest() {
        assertTrue(validator.validate(validMember()).isEmpty());
    }

    @Test
    void emptyMemberFormTest() {
        Set<String> fields = invalidFields(new MemberForm());
        assertTrue(fields.containsAll(Set.of("fullName", "email", "birthDate", "gymId")), fields.toString());
    }

    @Test
    void memberEmailTest() {
        MemberForm form = validMember();
        form.setEmail("not-an-email");
        assertTrue(invalidFields(form).contains("email"));
    }

    @Test
    void memberPhoneTest() {
        MemberForm form = validMember();
        form.setPhone("call me maybe");
        assertTrue(invalidFields(form).contains("phone"));

        form.setPhone("");
        assertFalse(invalidFields(form).contains("phone"));
    }

    @Test
    void workoutItemWithnegativeWeightTest() {
        WorkoutPlanItemForm form = new WorkoutPlanItemForm(1L, 3, 10, new BigDecimal("-5"), 60, "Day 1", 1);
        assertTrue(invalidFields(form).contains("weightKg"));
    }

    @Test
    void workoutItemWithValidFormTest() {
        WorkoutPlanItemForm form = new WorkoutPlanItemForm(1L, 3, 10, new BigDecimal("42.50"), 60, "Day 1", 1);
        Set<ConstraintViolation<WorkoutPlanItemForm>> violations = validator.validate(form);
        assertTrue(violations.isEmpty(), violations.toString());
    }
}