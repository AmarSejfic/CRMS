package edu.service;

import com.mongodb.client.model.Updates;
import edu.model.CriminalRecord;
import edu.repository.CriminalRecordRepository;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public class CriminalRecordService {

    private final CriminalRecordRepository repository;

    public CriminalRecordService() {
        this.repository = new CriminalRecordRepository();
    }

    public CriminalRecord addRecord(CriminalRecord record) {
        repository.save(record);
        return record;
    }

    public List<CriminalRecord> getAllRecords() {
        return repository.findAll();
    }

    public Optional<CriminalRecord> findRecordByAppId(String recordId) {
        return repository.findByRecordId(recordId);
    }

    public Optional<CriminalRecord> findRecordByObjectId(ObjectId id) {
        return repository.findById(id);
    }

    public boolean updateRecord(ObjectId id, CriminalRecord r) {
        if (repository.findById(id).isEmpty()) {
            return false;
        }
        Bson updates = Updates.combine(
                Updates.set("recordId", r.getRecordId()),
                Updates.set("name", r.getName()),
                Updates.set("crime", r.getCrime()),
                Updates.set("sentenceYears", r.getSentenceYears()),
                Updates.set("gender", r.getGender()),
                Updates.set("nationality", r.getNationality()),
                Updates.set("bailStatus", r.getBailStatus()),
                Updates.set("jailTerm", r.getJailTerm())
        );
        repository.update(id, updates);
        return true;
    }

    public boolean deleteRecord(ObjectId id) {
        if (repository.findById(id).isPresent()) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean deleteRecordByAppId(String recordId) {
        Optional<CriminalRecord> record = repository.findByRecordId(recordId);
        if (record.isPresent()) {
            repository.deleteById(record.get().getId());
            return true;
        }
        return false;
    }
}