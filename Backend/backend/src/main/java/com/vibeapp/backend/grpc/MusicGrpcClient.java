package com.vibeapp.backend.grpc;

import com.vibeapp.grpc.MusicServiceGrpc;
import com.vibeapp.grpc.BatchScoreRequest;
import com.vibeapp.grpc.BatchScoreResponse;
import com.vibeapp.grpc.FloatVector;
import com.vibeapp.grpc.ScoreRequest;
import com.vibeapp.grpc.ScoreResponse;
import com.vibeapp.grpc.VectorizeRequest;
import com.vibeapp.backend.metrics.VibeMetrics;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Acts as the networking pipeline connecting Spring Boot directly to the Python FastAPI gRPC cluster.
 */
@Service
public class MusicGrpcClient {

    @GrpcClient("vibe-ml")
    private MusicServiceGrpc.MusicServiceBlockingStub musicStub;

    private final VibeMetrics vibeMetrics;

    public MusicGrpcClient(VibeMetrics vibeMetrics) {
        this.vibeMetrics = vibeMetrics;
    }

    /**
     * Converts raw text artists into a FloatVector float array utilizing Python's math arrays over the network.
     */
    public float[] vectorize(List<String> artists, List<Float> weights) {
        long start = System.currentTimeMillis();

        VectorizeRequest request = VectorizeRequest.newBuilder()
                .addAllArtistNames(artists)
                .addAllPlayWeights(weights)
                .build();

        FloatVector response = musicStub.vectorize(request);
        
        float[] vector = new float[response.getValuesCount()];
        for (int i = 0; i < response.getValuesCount(); i++) {
            vector[i] = response.getValues(i);
        }

        vibeMetrics.recordGrpcVectorize(System.currentTimeMillis() - start);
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

    /**
     * Scores one user's vector against N other users' vectors in a SINGLE gRPC call.
     *
     * WHY NOT N SEPARATE CALLS?
     * For a feed of 20 users, one BatchScore call takes ~5ms.
     * Twenty individual Score calls would take ~100ms (network overhead per call).
     * This is a 20x speedup that matters for responsive mobile feeds.
     */
    public List<Float> batchScore(List<Float> baseVector, List<List<Float>> otherVectors) {
        long start = System.currentTimeMillis();

        FloatVector.Builder baseBuilder = FloatVector.newBuilder();
        for (float val : baseVector) baseBuilder.addValues(val);

        BatchScoreRequest.Builder requestBuilder = BatchScoreRequest.newBuilder()
                .setBaseVector(baseBuilder);

        for (List<Float> otherVec : otherVectors) {
            FloatVector.Builder otherBuilder = FloatVector.newBuilder();
            for (float val : otherVec) otherBuilder.addValues(val);
            requestBuilder.addComparisonVectors(otherBuilder);
        }

        BatchScoreResponse response = musicStub.batchScore(requestBuilder.build());

        List<Float> scores = new ArrayList<>();
        for (float s : response.getScoresList()) {
            scores.add(s);
        }

        vibeMetrics.recordGrpcBatchScore(System.currentTimeMillis() - start);
        return scores;
    }
}
