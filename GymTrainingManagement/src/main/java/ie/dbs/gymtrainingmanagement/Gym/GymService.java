package ie.dbs.gymtrainingmanagement.Gym;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GymService {
    private final GymRepository gymRepository;

    public GymService(GymRepository gymRepository) {
        this.gymRepository = gymRepository;
    }

    @Transactional
    public Gym createGym(GymForm form) {
        Gym gym = new Gym(
                form.getName().trim(),
                blankToNull(form.getPhone()),
                buildAddress(form));
        return gymRepository.save(gym);
    }

    @Transactional(readOnly = true)
    public Page<Gym> getGyms(Pageable pageable) {
        return gymRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Gym> getAllGyms() {
        return gymRepository.findAll(Sort.by("name").ascending());
    }
    @Transactional(readOnly = true)
    public Gym getGymById(Long id) {
        return gymRepository.findById(id).orElse(null);
    }

    @Transactional
    public Gym updateGym(Long id, GymForm form) {
        Gym gym = gymRepository.findById(id).orElse(null);
        if (gym == null) return null;

        gym.setName(form.getName().trim());
        gym.setPhone(blankToNull(form.getPhone()));
        gym.setAddress(buildAddress(form));
        return gymRepository.save(gym);
    }

    @Transactional
    public boolean deleteGym(Long id) {
        if (!gymRepository.existsById(id)) return false;
        gymRepository.deleteById(id);
        // Forces the delete now, so a foreign key error (gym still has members or equipment)
        // is thrown here and the controller can show a message.
        gymRepository.flush();
        return true;
    }

    private Address buildAddress(GymForm form) {
        String eircode = blankToNull(form.getEircode());
        return new Address(
                form.getStreet().trim(),
                form.getCity().trim(),
                form.getCounty().trim(),
                eircode == null ? null : eircode.toUpperCase());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
