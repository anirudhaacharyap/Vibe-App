package com.vibeapp.backend.grpc;

import com.vibeapp.backend.kafka.event.GpsPingEvent;
import com.vibeapp.grpc.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * EventGrpcClient — Calls FastAPI's DetectCluster RPC via gRPC.
 *
 * Sends a batch of GPS coordinates to the Python DBSCAN algorithm
 * and receives back whether an event cluster was detected.
 */
@Service
public class EventGrpcClient {

    @GrpcClient("vibe-ml")
    private EventServiceGrpc.EventServiceBlockingStub eventStub;

    /**
     * Sends GPS pings to Python's DBSCAN clustering algorithm.
     *
     * @param pings List of recent GPS ping events
     * @return DetectClusterResponse with isEvent, centerLat, centerLng, userCount
     */
    public DetectClusterResponse detectCluster(List<GpsPingEvent> pings) {
        DetectClusterRequest.Builder requestBuilder = DetectClusterRequest.newBuilder();

        for (GpsPingEvent ping : pings) {
            requestBuilder.addCoordinates(
                    UserCoordinate.newBuilder()
                            .setUserId(ping.getUserId().toString())
                            .setLat(ping.getLat())
                            .setLng(ping.getLng())
                            .build()
            );
        }

        return eventStub.detectCluster(requestBuilder.build());
    }
}
