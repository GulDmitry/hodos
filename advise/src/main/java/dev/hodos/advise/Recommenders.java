package dev.hodos.advise;

import dev.hodos.core.advise.Recommender;
import dev.hodos.core.finding.Finding;
import java.util.List;
import java.util.function.Predicate;

public final class Recommenders {

  private Recommenders() {}

  public static List<Recommender> all(Predicate<Finding> exempt, List<String> index) {
    return List.of(
        new SplitNodeRecommender(exempt),
        new FlattenIndexRecommender(index),
        new QualifyReferenceRecommender(),
        new MoveToOwnerRecommender(),
        new RenameCollisionRecommender(),
        new DeclareLocalScopeRecommender(),
        new OneSourceRecommender(),
        new TypedFieldRecommender(),
        new AcceptanceLinkRecommender(),
        new SplitByAggregateRecommender(),
        new MoveBetweenLayersRecommender(),
        new IntentCoverageRecommender(),
        new SplitSubjectsRecommender());
  }
}
