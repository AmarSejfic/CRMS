package edu.service;

import com.mongodb.client.model.Updates;
import edu.model.ChargeSheet;
import edu.repository.ChargeSheetRepository;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public class ChargeSheetService {

    private final ChargeSheetRepository repository;

    public ChargeSheetService() {
        this.repository = new ChargeSheetRepository();
    }

    public void addChargeSheet(ChargeSheet chargeSheet) {
        repository.save(chargeSheet);
    }

    public List<ChargeSheet> getAllChargeSheets() {
        return repository.findAll();
    }

    public Optional<ChargeSheet> getChargeSheetByObjectId(ObjectId id) {
        return repository.findById(id);
    }

    public Optional<ChargeSheet> getChargeSheetByCaseNumber(String caseNumber) {
        return repository.findByCaseNumber(caseNumber);
    }

    public List<ChargeSheet> getChargeSheetsByCriminalRecordId(ObjectId criminalRecordId) {
        return repository.findByField("criminalRecordId", criminalRecordId);
    }

    public boolean updateChargeSheet(ObjectId id, ChargeSheet cs) {
        if (repository.findById(id).isEmpty()) {
            return false;
        }
        Bson updates = Updates.combine(
                Updates.set("caseNumber", cs.getCaseNumber()),
                Updates.set("criminalRecordId", cs.getCriminalRecordId()),
                Updates.set("criminalName", cs.getCriminalName()),
                Updates.set("crimeTitle", cs.getCrimeTitle()),
                Updates.set("charges", cs.getCharges()),
                Updates.set("dateFiled", cs.getDateFiled()),
                Updates.set("status", cs.getStatus()),
                Updates.set("filedBy", cs.getFiledBy())
        );
        repository.update(id, updates);
        return true;
    }

    public boolean deleteChargeSheet(ObjectId id) {
        if (repository.findById(id).isPresent()) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean deleteChargeSheetByCaseNumber(String caseNumber) {
        Optional<ChargeSheet> cs = repository.findByCaseNumber(caseNumber);
        if (cs.isPresent()) {
            repository.deleteById(cs.get().getId());
            return true;
        }
        return false;
    }
}