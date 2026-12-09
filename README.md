<div align="center">

# VibraCheck

**Portable machine vibration analysis for Android**

Transform your smartphone into a portable vibration monitoring tool.<br>
Built for electrical engineering, signal processing, and academic experimentation.

![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square)
![Gradle](https://img.shields.io/badge/Gradle-8.9-02303A?style=flat-square&logo=gradle)
![DSP](https://img.shields.io/badge/DSP-FFT%20%2F%20RMS-0F766E?style=flat-square)
![Offline](https://img.shields.io/badge/Mode-Offline-64748B?style=flat-square)
![Status](https://img.shields.io/badge/Status-Academic%20Preview-D97706?style=flat-square)

[Download](#download) · [Features](#features) · [Quick Start](#quick-start) · [Build](#build-from-source) · [Documentation](#documentation)

</div>

---

## Overview

VibraCheck is an Android application for preliminary machine vibration monitoring using a smartphone's built-in three-axis accelerometer. It processes vibration signals locally, visualizes their frequency content, and identifies increases in vibration relative to a machine-specific baseline.

Developed as an undergraduate Electrical Engineering project for **Pemrograman untuk Pemecahan Masalah**, VibraCheck combines mobile sensing, digital signal processing, and robust statistics without requiring external hardware for basic demonstrations.

> [!NOTE]
> Academic prototype. The supplied numerical test report records 19 successful checks. Android build, installation, and physical-machine validation have not been independently confirmed. This is not a certified diagnostic instrument.

## Features

| Capability | Description |
| :--- | :--- |
| **Sensor acquisition** | Three-axis acceleration, timestamps, actual sampling rate and data-quality checks |
| **Time-domain analysis** | Resultant and per-axis RMS, peak acceleration and crest factor |
| **Frequency-domain analysis** | Hann window, FFT spectrum and dominant frequency |
| **Baseline monitoring** | Machine-specific reference using median and MAD |
| **Visualization** | Time-domain signals and frequency spectrum |
| **Data management** | Local history and CSV export for further analysis |
| **Simulation** | Synthetic signal demonstration without a physical machine |
| **Offline processing** | No internet or location permission required |

## Download

**Requirements:** Android 7.0 (API 24) or later, with an accelerometer.

Open **Releases** in the repository sidebar and download `VibraCheck.apk` from the assets of an available pre-release. If no release has been published, obtain the APK from **Actions → Build VibraCheck APK → successful run → Artifacts → VibraCheck-APK** (sign-in and repository access required).

Extract the artifact ZIP if necessary and open the APK on your Android device. Allow installation from the selected source if prompted, and disable that permission afterward.

> [!IMPORTANT]
> Distributed builds use debug signing for academic testing. Updates from different CI builds may require uninstalling the previous version. Export important measurement data first.

## Quick Start

1. Enter a machine name and operating condition (e.g. `Fan A - Speed 1`).
2. With the machine switched off, secure the phone on a safe stationary surface away from moving, hot or energized parts.
3. Record at least five normal baseline measurements (15–30 recommended).
4. Measure vibration for approximately 10 seconds under consistent speed, load, orientation and mounting conditions.
5. Review RMS, FFT spectrum and baseline comparison. Export CSV if needed.

The synthetic simulation mode is available for testing without a machine. Simulated records are not stored in the measurement history or baseline. Exported CSV contains resampled, mean-removed data rather than raw sensor samples.

## How It Works


```mermaid
flowchart TD
    A[Accelerometer X Y Z and timestamps] --> B[Data quality checks]
    B --> C[Linear resampling and mean removal]
    C --> D[RMS, peak, crest factor]
    C --> E[Hann window and FFT]
    D --> F[Reference median and MAD]
    E --> G[Combined spectrum and dominant frequency]
    F --> H[Results and history]
    G --> H
    H --> I[CSV export]
```

RMS acceleration is calculated after subtracting the mean of each axis:

$$a_{RMS}=\sqrt{\frac{1}{N}\sum_{n=0}^{N-1}(a_x'[n]^2+a_y'[n]^2+a_z'[n]^2)}$$

A one-sided Hann-windowed FFT is calculated for each axis and combined using the Euclidean norm. Dominant frequency is searched from 2 Hz to 0.4 times the actual sampling rate.

Vibration increase is scored using the reference median $m$ and MAD:

$$Z=\frac{a_{RMS}-m}{\max(1.4826\,MAD,\;0.05m,\;0.01\;\mathrm{m/s^2})}$$

| Score | Classification |
| --- | --- |
| Z < 3 | Within reference range |
| 3 ≤ Z < 6 | Change detected |
| Z ≥ 6 | Large change |

Classification requires at least five baseline records. It is withheld when baseline median is below 0.02 m/s² or the sampling rate differs by more than 10% from any reference. Thresholds and denominator floors are project-specific design choices, not validated industrial fault limits.

## Build from Source

### Prerequisites

| Tool | Version |
| :--- | :--- |
| JDK | 17 |
| Gradle | 8.9 |
| Android Gradle Plugin | 8.7.3 |
| Android SDK | 35 |
| Build Tools | 35.0.0 |

Clone or download this repository, then run from its root directory:

```bash
gradle :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`. A Gradle wrapper is not included; use an installed Gradle distribution or Android Studio.

### GitHub Actions

The [build workflow](.github/workflows/build.yml) supports pushes to `main` or `master`, manual runs and version tags (`v*`). It runs DSP tests, builds the debug APK, verifies its signature, generates SHA-256 checksums and uploads the artifact. Version tags additionally publish a pre-release after a successful build.

```mermaid
flowchart LR
    A[Push or manual run] --> B[DSP tests]
    B --> C[Build APK]
    C --> D[Verify signature and checksum]
    D --> E[Artifact]
    E -->|Version tag| F[Pre-release]
```

See the [deployment guide](docs/DEPLOYMENT.md) for configuration and troubleshooting.

## Testing

Run the platform-independent DSP tests using JDK 17 and Bash:

```bash
bash tests/run.sh
```

| Synthetic test | Expected | Recorded result |
| :--- | ---: | ---: |
| Sampling rate | 200 Hz | 200 Hz |
| Dominant frequency | 25 Hz | 25 Hz |
| Resultant RMS | 0.608276 m/s² | 0.608276 m/s² |
| Z-axis RMS after DC removal | 0.070711 m/s² | 0.070711 m/s² |

See the [numerical test report](tests/results.txt) for all 19 checks. These tests validate computation, not sensor accuracy or fault detection performance.

## Project Structure

```text
VibraCheck/
├── .github/workflows/   # CI and APK distribution
├── app/                 # Android application
│   └── src/main/java/id/vibracheck/app/
│       ├── MainActivity.java
│       └── Signal.java
├── docs/                # Algorithm and deployment documentation
├── tests/               # Standalone DSP tests
├── build.gradle
├── settings.gradle
└── README.md
```

## Documentation

| Document | Contents |
| :--- | :--- |
| [Algorithm](docs/ALGORITHM.md) | Mathematical formulation, signal processing and quality control |
| [Deployment](docs/DEPLOYMENT.md) | GitHub Actions, installation and troubleshooting |
| [Test report](tests/results.txt) | Recorded numerical verification |

## Limitations & Roadmap

Accuracy depends on sensor bandwidth, mounting and sampling quality. Mean removal assumes fixed orientation; interpolation does not eliminate aliasing. Classification detects RMS increases only, and dominant frequency is not necessarily rotational frequency. The application does not establish ISO compliance or identify specific faults.

Planned validation:

- [ ] Android build and installation verification
- [ ] Frequency comparison against a tachometer or known vibration source
- [ ] RMS comparison against a calibrated reference sensor
- [ ] Repeatability and false-alarm evaluation

## References


1. Paramo-Balsa et al. (2022). *Measurement of the Speed of Induction Motors Based on Vibration with a Smartphone*. Applied Sciences, 12(7), 3371. [DOI](https://doi.org/10.3390/app12073371).
2. Ginart et al. (2011). *Smart Phone Machinery Vibration Measurement*. IEEE Aerospace Conference. [DOI](https://doi.org/10.1109/AERO.2011.5747577).
3. Harris, F. J. (1978). *On the Use of Windows for Harmonic Analysis with the Discrete Fourier Transform*. Proceedings of the IEEE, 66(1), 51–83. [DOI](https://doi.org/10.1109/PROC.1978.10837).
4. NIST/SEMATECH. [Detection of Outliers](https://itl.nist.gov/div898/handbook/eda/section3/eda35h.htm).
5. Android Developers. [Sensors overview](https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview).

## Contributing

For reproducible bug reports, include the Android version, device model, steps to reproduce, and relevant logs. For algorithm changes, include the rationale and corresponding numerical tests.

## License

No license is specified in the supplied project. The repository owner should select a license before permitting redistribution or reuse.

---

<div align="center">

**VibraCheck** · Electrical Engineering · Academic Project

</div>
