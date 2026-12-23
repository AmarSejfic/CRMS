package edu.service;

import com.mongodb.client.model.Updates;
import edu.model.Complaint;
import edu.repository.ComplaintRepository;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Optional;

public class ComplaintService {

    private final ComplaintRepository repository;

    public ComplaintService() {
        this.repository = new ComplaintRepository();
    }

    public void addComplaint(Complaint complaint) {
        repository.save(complaint);
    }

    public List<Complaint> getAllComplaints() {
        return repository.findAll();
    }

    public Optional<Complaint> getComplaintById(ObjectId id) {
        return repository.findById(id);
    }

    public List<Complaint> getComplaintsByReporter(String reportedBy) {
        return repository.findByField("reportedBy", reportedBy);
    }

    public boolean updateComplaint(ObjectId id, Complaint c) {
        if (repository.findById(id).isEmpty()) {
            return false;
        }
        Bson updates = Updates.combine(
                Updates.set("title", c.getTitle()),
                Updates.set("category", c.getCategory()),
                Updates.set("location", c.getLocation()),
                Updates.set("date", c.getDate()),
                Updates.set("status", c.getStatus()),
                Updates.set("description", c.getDescription()),
                Updates.set("reportedBy", c.getReportedBy())
        );
        repository.update(id, updates);
        return true;
    }

    public boolean deleteComplaint(ObjectId id) {
        if (repository.findById(id).isPresent()) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }
}