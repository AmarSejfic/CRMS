package edu.service;

import com.mongodb.client.model.Updates;
import edu.model.Crime;
import edu.model.CrimeType;
import edu.repository.CrimeRepository;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public class CrimeService {

    private final CrimeRepository repository;

    public CrimeService() {
        this.repository = new CrimeRepository();
    }

    public Crime addCrime(Crime crime) {
        repository.save(crime);
        return crime;
    }

    public List<Crime> getAllCrimes() {
        return repository.findAll();
    }

    public Optional<Crime> getCrimeByObjectId(ObjectId id) {
        return repository.findById(id);
    }

    public Optional<Crime> getCrimeByAppId(String crimeId) {
        return repository.findByCrimeId(crimeId);
    }

    public List<Crime> getCrimesByType(CrimeType type) {
        return repository.findByField("type", type.name());
    }

    public boolean updateCrime(ObjectId id, Crime c) {
        if (repository.findById(id).isEmpty()) {
            return false;
        }
        Bson updates = Updates.combine(
                Updates.set("crimeId", c.getCrimeId()),
                Updates.set("title", c.getTitle()),
                Updates.set("type", c.getType().name()),
                Updates.set("location", c.getLocation()),
                Updates.set("date", c.getDate()),
                Updates.set("status", c.getStatus()),
                Updates.set("xCoordinate", c.getXCoordinate()),
                Updates.set("yCoordinate", c.getYCoordinate())
        );
        repository.update(id, updates);
        return true;
    }

    public boolean deleteCrime(ObjectId id) {
        if (repository.findById(id).isPresent()) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean deleteCrimeByAppId(String crimeId) {
        Optional<Crime> crime = repository.findByCrimeId(crimeId);
        if (crime.isPresent()) {
            repository.deleteById(crime.get().getId());
            return true;
        }
        return false;
    }
}