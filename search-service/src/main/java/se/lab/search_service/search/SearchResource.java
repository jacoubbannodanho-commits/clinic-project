package se.lab.search_service.search;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import se.lab.search_service.client.*;
import se.lab.search_service.dto.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Path("/api/search")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SearchResource {

    @Inject
    @RestClient
    PatientClient patientClient;

    @Inject
    @RestClient
    ConditionClient conditionClient;

    @Inject
    @RestClient
    EncounterClient encounterClient;

    @Inject
    @RestClient
    PractitionerClient practitionerClient;

    // ============================
    // 1) Sök patienter
    // ============================

    @GET
    @Path("/patients")
    public Uni<List<PatientSearchResult>> searchPatients(
            @QueryParam("name") String name,
            @QueryParam("ssn") String ssn,
            @QueryParam("conditionCode") String conditionCode
    ) {
        if (ssn != null && !ssn.isBlank()) {
            return searchBySsn(ssn);
        }
        if (name != null && !name.isBlank()) {
            return searchByName(name);
        }
        if (conditionCode != null && !conditionCode.isBlank()) {
            return searchByConditionCode(conditionCode);
        }

        // default: alla patienter + deras diagnoser
        return patientClient.getAll()
                .onItem().transformToUni(patients -> {
                    List<Uni<PatientSearchResult>> unis = new ArrayList<>();
                    for (PatientDto p : patients) {
                        Uni<PatientSearchResult> u = conditionClient.forPatient(p.id)
                                .onItem().transform(conds -> {
                                    PatientSearchResult r = new PatientSearchResult();
                                    r.patient = p;
                                    r.conditions = conds;
                                    return r;
                                });
                        unis.add(u);
                    }
                    return Uni.combine().all().unis(unis)
                            .combinedWith(list -> (List<PatientSearchResult>) list);
                });
    }

    private Uni<List<PatientSearchResult>> searchBySsn(String ssn) {
        return patientClient.findBySsn(ssn)
                .onItem().transformToUni(p -> {
                    if (p == null) {
                        return Uni.createFrom().item(List.<PatientSearchResult>of());
                    }
                    return conditionClient.forPatient(p.id)
                            .onItem().transform(conds -> {
                                PatientSearchResult r = new PatientSearchResult();
                                r.patient = p;
                                r.conditions = conds;
                                return List.of(r);
                            });
                });
    }

    private Uni<List<PatientSearchResult>> searchByName(String name) {
        return patientClient.searchByName(name)
                .onItem().transformToUni(patients -> {
                    if (patients.isEmpty()) {
                        return Uni.createFrom().item(List.<PatientSearchResult>of());
                    }

                    List<Uni<PatientSearchResult>> unis = new ArrayList<>();
                    for (PatientDto p : patients) {
                        Uni<PatientSearchResult> u = conditionClient.forPatient(p.id)
                                .onItem().transform(conds -> {
                                    PatientSearchResult r = new PatientSearchResult();
                                    r.patient = p;
                                    r.conditions = conds;
                                    return r;
                                });
                        unis.add(u);
                    }

                    return Uni.combine().all().unis(unis)
                            .combinedWith(list -> (List<PatientSearchResult>) list);
                });
    }

    private Uni<List<PatientSearchResult>> searchByConditionCode(String code) {
        return conditionClient.byCode(code)
                .onItem().transformToUni(conditions -> {
                    if (conditions.isEmpty()) {
                        return Uni.createFrom().item(List.<PatientSearchResult>of());
                    }

                    // gruppera diagnoser per patient
                    Map<Long, List<ConditionDto>> byPatient =
                            conditions.stream()
                                    .collect(Collectors.groupingBy(c -> c.patientId));

                    List<Uni<PatientSearchResult>> unis = new ArrayList<>();
                    for (Map.Entry<Long, List<ConditionDto>> entry : byPatient.entrySet()) {
                        Long patientId = entry.getKey();
                        List<ConditionDto> conds = entry.getValue();

                        Uni<PatientSearchResult> u = patientClient.getById(patientId)
                                .onItem().transform(p -> {
                                    PatientSearchResult r = new PatientSearchResult();
                                    r.patient = p;
                                    r.conditions = conds;
                                    return r;
                                });
                        unis.add(u);
                    }

                    return Uni.combine().all().unis(unis)
                            .combinedWith(list -> (List<PatientSearchResult>) list);
                });
    }

    // ============================
    // 2) Sök via läkare + dag
    // ============================

    @GET
    @Path("/practitioners/{practitionerId}/day")
    public Uni<DoctorDaySummary> searchDoctorDay(
            @PathParam("practitionerId") Long practitionerId,
            @QueryParam("date") String date // yyyy-MM-dd
    ) {
        // hämta läkaren
        Uni<PractitionerDto> practitionerUni = practitionerClient.all()
                .onItem().transform(list -> list.stream()
                        .filter(p -> Objects.equals(p.id, practitionerId))
                        .findFirst()
                        .orElse(null)
                );

        // hämta encounters den dagen
        Uni<List<EncounterDto>> encountersUni =
                encounterClient.forPractitionerOnDate(practitionerId, date);

        // för varje encounter, hämta patient
        Uni<List<DoctorDayEncounterResult>> detailsUni = encountersUni
                .onItem().transformToUni(encounters -> {

                    List<Uni<DoctorDayEncounterResult>> unis = new ArrayList<>();

                    for (EncounterDto e : encounters) {
                        Uni<DoctorDayEncounterResult> u = patientClient.getById(e.patientId)
                                .onItem().transform(p -> {
                                    DoctorDayEncounterResult r = new DoctorDayEncounterResult();
                                    r.patient = p;
                                    r.encounter = e;
                                    return r;
                                });
                        unis.add(u);
                    }

                    return Uni.combine().all().unis(unis)
                            .combinedWith(list -> (List<DoctorDayEncounterResult>) list);
                });

        return Uni.combine().all().unis(practitionerUni, detailsUni).asTuple()
                .onItem().transform(tuple -> {
                    PractitionerDto practitioner = tuple.getItem1();
                    List<DoctorDayEncounterResult> details = tuple.getItem2();

                    DoctorDaySummary summary = new DoctorDaySummary();
                    summary.practitioner = practitioner;
                    summary.date = LocalDate.parse(date);
                    summary.encounters = details;
                    return summary;
                });
    }
}
