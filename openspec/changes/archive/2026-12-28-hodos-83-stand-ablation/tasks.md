## 1. Ranked ablation
- [x] 1.1 `Metric`: `mrr` and `recall-at-10`; `ThresholdFile` reads them and lists the classes
- [x] 1.2 `RankedAblation`, `NavAblateCommand`: `--ranked`, `--arms`, `--format`
- [x] 1.3 `stand/thresholds/`: eight defect classes, twelve advice kinds
- [x] 1.4 `--ranked` scores the advice kinds (`AdviceAblate`); advice thresholds expect a rise; `vague-word` gets an `mrr` threshold
