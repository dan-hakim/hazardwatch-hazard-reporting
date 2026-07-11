package com.hazardapp.crowdsource.model;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Single point of contact between the app and Firestore ("the server").
 * All hazard markers are downloaded dynamically from here — never hard-coded.
 */
public class HazardRepository {

    private static final String COLLECTION = "hazards";

    private final CollectionReference hazardsRef;

    public HazardRepository() {
        hazardsRef = FirebaseFirestore.getInstance().collection(COLLECTION);
    }

    public interface HazardListListener {
        void onUpdate(List<Hazard> hazards);
        void onError(Exception e);
    }

    public interface SubmitListener {
        void onSuccess();
        void onFailure(Exception e);
    }

    /**
     * Adds a new hazard report to Firestore. reportedAt is auto-filled server-side.
     */
    public void submitHazard(Hazard hazard, SubmitListener listener) {
        hazardsRef.add(hazard)
                .addOnSuccessListener(docRef -> listener.onSuccess())
                .addOnFailureListener(listener::onFailure);
    }

    /**
     * Live-listens to the hazards collection so new reports appear on the map
     * for all users in real time, without needing to hard-code or manually refresh.
     */
    public ListenerRegistration listenForHazards(HazardListListener listener) {
        return hazardsRef.addSnapshotListener((QuerySnapshot snapshots, com.google.firebase.firestore.FirebaseFirestoreException e) -> {
            if (e != null) {
                listener.onError(e);
                return;
            }
            List<Hazard> hazards = new ArrayList<>();
            if (snapshots != null) {
                snapshots.forEach(doc -> {
                    Hazard h = doc.toObject(Hazard.class);
                    h.setId(doc.getId());
                    hazards.add(h);
                });
            }
            listener.onUpdate(hazards);
        });
    }
}
