package ie.dbs.gymtrainingmanagement.Member;
import ie.dbs.gymtrainingmanagement.Common.FieldValidationException;
import ie.dbs.gymtrainingmanagement.Gym.Gym;
import ie.dbs.gymtrainingmanagement.Gym.GymRepository;
import ie.dbs.gymtrainingmanagement.Login.Login;
import ie.dbs.gymtrainingmanagement.Login.LoginRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock MemberRepository memberRepository;
    @Mock GymRepository gymRepository;
    @Mock LoginRepository loginRepository;
    MemberService service;

    @BeforeEach
    void setUp() {
        service = new MemberService(memberRepository, gymRepository, loginRepository);
    }

    private MemberForm validForm() {
        return new MemberForm("  Joao Carniel  ", "  JOAO@GMAIL.COM ", "0851234567",
                LocalDate.of(1995, 5, 20), 1L, null, true);
    }

    @Test
    void createMemberTest() {
        when(gymRepository.findById(1L)).thenReturn(Optional.of(new Gym()));
        when(memberRepository.existsByEmailIgnoreCase("joao@gmail.com")).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenAnswer(inv -> inv.getArgument(0));

        service.createMember(validForm());

        ArgumentCaptor<Member> saved = ArgumentCaptor.forClass(Member.class);
        verify(memberRepository).save(saved.capture());
        assertEquals("Joao Carniel", saved.getValue().getFullName());
        assertEquals("joao@gmail.com", saved.getValue().getEmail());
        assertEquals(LocalDate.now(), saved.getValue().getRegistrationDate());
    }

    @Test
    void createMemberWithDuplicateEmailTest() {
        when(gymRepository.findById(1L)).thenReturn(Optional.of(new Gym()));
        when(memberRepository.existsByEmailIgnoreCase("joao@gmail.com")).thenReturn(true);

        FieldValidationException ex =
                assertThrows(FieldValidationException.class, () -> service.createMember(validForm()));

        assertEquals("email", ex.getField());
        verify(memberRepository, never()).save(any());
    }

    @Test
    void createMemberWithUnknownGymTe() {
        when(gymRepository.findById(1L)).thenReturn(Optional.empty());

        FieldValidationException ex =
                assertThrows(FieldValidationException.class, () -> service.createMember(validForm()));

        assertEquals("gymId", ex.getField());
        verify(memberRepository, never()).save(any());
    }

    @Test
    void createMemberWithLoginAlreadyLinkedToAnotherMemberTest() {
        MemberForm form = validForm();
        form.setLoginId(7L);
        Login login = new Login("bob", "hash", null, true);
        when(gymRepository.findById(1L)).thenReturn(Optional.of(new Gym()));
        when(loginRepository.findById(7L)).thenReturn(Optional.of(login));
        when(memberRepository.countOtherMembersUsingLogin(eq(login), anyLong())).thenReturn(1L);

        FieldValidationException ex =
                assertThrows(FieldValidationException.class, () -> service.createMember(form));

        assertEquals("loginId", ex.getField());
        verify(memberRepository, never()).save(any());
    }

    @Test
    void updateMemberWithEmailUsedByAnotherMemberTest() {
        when(memberRepository.findById(5L)).thenReturn(Optional.of(new Member()));
        when(gymRepository.findById(1L)).thenReturn(Optional.of(new Gym()));
        when(memberRepository.existsByEmailIgnoreCaseAndIdNot("joao@gmail.com", 5L)).thenReturn(true);

        FieldValidationException ex =
                assertThrows(FieldValidationException.class, () -> service.updateMember(5L, validForm()));

        assertEquals("email", ex.getField());
    }

    @Test
    void deleteMemberTest() {
        when(memberRepository.existsById(5L)).thenReturn(true);

        assertTrue(service.deleteMember(5L));
        verify(memberRepository).deleteById(5L);
    }
}