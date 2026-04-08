package com.vibeapp.backend.grpc;

import com.vibeapp.grpc.MusicServiceGrpc;
import com.vibeapp.grpc.BatchScoreRequest;
import com.vibeapp.grpc.BatchScoreResponse;
import com.vibeapp.grpc.FloatVector;
import com.vibeapp.grpc.ScoreRequest;
import com.vibeapp.grpc.ScoreResponse;
import com.vibeapp.grpc.VectorizeRequest;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Acts as the networking pipeline connecting Spring Boot directly to the Python FastAPI gRPC cluster.
 */
@Service
public class MusicGrpcClient {

    // net.devh automatically tracks destination topologies defined in application.yaml under "vibe-ml"
    @GrpcClient("vibe-ml")
    private MusicServiceGrpc.MusicServiceBlockingStub musicStub;

    /**
     * Converts raw text artists into a FloatVector float array utilizing Python's math arrays over the network.
     */
    public float[] vectorize(List<String> artists, List<Float> weights) {
        VectorizeRequest request = VectorizeRequest.newBuilder()
                .addAllArtistNames(artists)
                .addAllPlayWeights(weights)
                .build();

        FloatVector response = musicStub.vectorize(request);
        
        float[] vector = new float[response.getValuesCount()];
        for (int i = 0; i < response.getValuesCount(); i++) {
            vector[i] = response.getValues(i);
        }
        return vector;
    }

    /**
     * Computes Cosine Similarity between two pre-calculated vectors in Python.
     */
    public float score(float[] vecA, float[] vecB) {
        FloatVector.Builder pbVecA = FloatVector.newBuilder();
        for (float val : vecA) pbVecA.addValues(val);

        FloatVector.Builder pbVecB = FloatVector.newBuilder();
        for (float val : vecB) pbVecB.addValues(val);

        ScoreRequest request = ScoreRequest.newBuilder()
                .setVectorA(pbVecA)
                .setVectorB(pbVecB)
                .build();

        ScoreResponse response = musicStub.score(request);
        return response.getSimilarityScore();
    }
}
