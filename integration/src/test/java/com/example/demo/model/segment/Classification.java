package com.example.demo.model.segment;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class Classification {
    private List<Segment> enrolled;
    private List<Segment> unenrolled;
}
