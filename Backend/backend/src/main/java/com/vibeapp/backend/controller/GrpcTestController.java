package com.vibeapp.backend.controller;

import com.vibeapp.backend.grpc.MusicGrpcClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class GrpcTestController {

    @Autowired
    private MusicGrpcClient musicGrpcClient;

    @GetMapping("/grpc-vectorize")
    public ResponseEntity<?> testVectorize() {
        List<String> artists = List.of("Harry Styles", "Taylor Swift");
        List<Float> weights = List.of(0.7f, 0.3f);
        float[] vector = musicGrpcClient.vectorize(artists, weights);
        
        return ResponseEntity.ok(Map.of(
            "vectorLength", vector.length,
            "firstFiveValues", 
            new float[]{vector[0], vector[1], vector[2], vector[3], vector[4]}
        ));
    }

    @GetMapping("/grpc-score")
    public ResponseEntity<?> testScore() {
        float[] vecA = musicGrpcClient.vectorize(
            List.of("Harry Styles", "Taylor Swift"),
            List.of(0.7f, 0.3f)
        );
        float[] vecB = musicGrpcClient.vectorize(
            List.of("Harry Styles", "Ed Sheeran"),
            List.of(0.6f, 0.4f)
        );
        float score = musicGrpcClient.score(vecA, vecB);
        
        return ResponseEntity.ok(Map.of("similarityScore", score));
    }
}
