package edu.service;

import com.mongodb.client.model.Updates;
import edu.model.Prisoner;
import edu.repository.PrisonerRepository;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public class PrisonerService {

    private final PrisonerRepository repository;

    public PrisonerService() {
        this.repository = new PrisonerRepository();
    }

    public void addPrisoner(Prisoner prisoner) {
        repository.save(prisoner);
    }

    public List<Prisoner> getAllPrisoners() {
        return repository.findAll();
    }

    public Optional<Prisoner> getPrisonerByObjectId(ObjectId id) {
        return repository.findById(id);
    }

    public Optional<Prisoner> getPrisonerByAppId(String prisonerId) {
        return repository.findByPrisonerId(prisonerId);
    }

    public List<Prisoner> getPrisonersByCriminalRecordId(ObjectId criminalRecordId) {
        return repository.findByField("criminalRecordId", criminalRecordId);
    }

    public List<Prisoner> getPrisonersByChargeSheetId(ObjectId chargeSheetId) {
        return repository.findByField("chargeSheetId", chargeSheetId);
    }

    public boolean updatePrisoner(ObjectId id, Prisoner p) {
        if (repository.findById(id).isEmpty()) {
            return false;
        }
        Bson updates = Updates.combine(
                Updates.set("prisonerId", p.getPrisonerId()),
                Updates.set("name", p.getName()),
                Updates.set("criminalRecordId", p.getCriminalRecordId()),
                Updates.set("chargeSheetId", p.getChargeSheetId()),
                Updates.set("crime", p.getCrime()),
                Updates.set("prison", p.getPrison()),
                Updates.set("sentence", p.getSentence()),
                Updates.set("status", p.getStatus()),
                Updates.set("dateIncarcerated", p.getDateIncarcerated()),
                Updates.set("addedBy", p.getAddedBy())
        );
        repository.update(id, updates);
        return true;
    }

    public boolean deletePrisoner(ObjectId id) {
        if (repository.findById(id).isPresent()) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean deletePrisonerByAppId(String prisonerId) {
        Optional<Prisoner> p = repository.findByPrisonerId(prisonerId);
        if (p.isPresent()) {
            repository.deleteById(p.get().getId());
            return true;
        }
        return false;
    }
}