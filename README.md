# Corner Detection (Java)

Interactive Java desktop app that finds corners in an image, written from scratch with `java.awt` and no image-processing libraries. Built for COMP 3301 (Visual Computing and Applications) at Memorial University of Newfoundland, starting from the course's skeleton code.

## Pipeline

1. **Derivatives**: convolves the image with a kernel to get horizontal and vertical intensity changes
2. **Corner Response**: scores each pixel with a Harris-style response, `det(A) - k * trace(A)^2`, with an adjustable sensitivity `k`
3. **Thresholding**: keeps pixels whose response passes an adjustable threshold
4. **Distance Transform**: computes the distance from each pixel to the nearest detected point
5. **Display Corners**: marks the detected corners on the image

## Files

| File | Purpose |
| --- | --- |
| `CornerDetection.java` | Main window, convolution, corner response, thresholding, distance transform |
| `ImageCanvas.java` | Image display component |
| `signal_hill.png`, `test.png` | Sample images |

## Run

```bash
javac *.java
java CornerDetection signal_hill.png
```

Any PNG path can be passed as the argument.
