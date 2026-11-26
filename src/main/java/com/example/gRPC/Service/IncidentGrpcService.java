package com.example.gRPC.Service;

import com.example.gRPC.client.ServiceNowClient;
import com.example.gRPC.grpc.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class IncidentGrpcService extends IncidentServiceGrpc.IncidentServiceImplBase {

    private final ServiceNowClient client;

    public IncidentGrpcService(ServiceNowClient client) {
        this.client = client;
    }

    @Override
    public void listIncidents(ListIncidentsRequest request,
                              StreamObserver<ListIncidentsReply> observer) {
        try {
            int limit = request.getLimit() > 0 ? request.getLimit() : 5;
            ListIncidentsReply.Builder reply = ListIncidentsReply.newBuilder();
            for (Map<String, Object> row : client.listIncidents(limit)) {
                reply.addIncidents(toMessage(row));
            }
            observer.onNext(reply.build());
            observer.onCompleted();
        } catch (Exception e) {
            observer.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void createIncident(CreateIncidentRequest request,
                               StreamObserver<IncidentMessage> observer) {
        try {
            Map<String, String> payload = Map.of(
                    "short_description", request.getShortDescription(),
                    "description", request.getDescription(),
                    "urgency", request.getUrgency().isEmpty() ? "3" : request.getUrgency(),
                    "impact", request.getImpact().isEmpty() ? "3" : request.getImpact());
            observer.onNext(toMessage(client.createIncident(payload)));
            observer.onCompleted();
        } catch (Exception e) {
            observer.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    private IncidentMessage toMessage(Map<String, Object> row) {
        return IncidentMessage.newBuilder()
                .setSysId(str(row.get("sys_id")))
                .setNumber(str(row.get("number")))
                .setShortDescription(str(row.get("short_description")))
                .setState(str(row.get("state")))
                .setUrgency(str(row.get("urgency")))
                .build();
    }

    private String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}
