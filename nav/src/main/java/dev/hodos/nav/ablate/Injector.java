package dev.hodos.nav.ablate;

import dev.hodos.core.port.Mutator;
import dev.hodos.core.port.SpecTree;

public interface Injector {

  String defect();

  MutatedTree inject(SpecTree clean, Sample sample, Mutator mutator);
}
