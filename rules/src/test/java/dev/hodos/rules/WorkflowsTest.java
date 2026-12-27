package dev.hodos.rules;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class WorkflowsTest {

  private final Workflows workflows = new Workflows();

  @Nested
  class Actions {

    @Test
    void everyActionIsPinnedToFullCommitShaWithItsVersionComment() {
      assertThat(workflows.steps())
          .isNotEmpty()
          .allSatisfy(step -> {
            assertThat(step.uses()).as(step.where()).matches("[\\w./-]+@[0-9a-f]{40}");
            assertThat(step.comment()).as(step.where()).matches("v\\d+(\\.\\d+)*");
          });
    }

    @Test
    void whenActionLineCarriesVersionCommentThenTheVersionIsRead() {
      assertThat(workflows.steps())
          .isNotEmpty()
          .extracting(Workflows.Step::comment)
          .allMatch(comment -> comment.matches("v\\d+(\\.\\d+)*"));
    }

    @Test
    void whenOneWorkflowInstallsOneNodeToolThenItRunsNpmCiOverTheCommittedLockfile() {
      assertThat(workflows.jobs())
          .flatExtracting(Workflows.Job::runs)
          .filteredOn(run -> run.contains("npm "))
          .isNotEmpty()
          .allSatisfy(run -> assertThat(run).contains("npm ci --prefix .github/npm"));
      assertThat(Path.of(System.getProperty("hodos.root"), ".github/npm/package-lock.json"))
          .exists();
      assertThat(Path.of(System.getProperty("hodos.root"), ".github/npm/package.json")).exists();
    }

    @Test
    void everyJobHoldsTimeoutMinutes() {
      assertThat(workflows.jobs())
          .isNotEmpty()
          .allSatisfy(job -> assertThat(job.timeoutMinutes()).as(job.where()).isNotBlank());
    }

    @Test
    void theGateJobFetchesTheHistoryPitestDiffReads() {
      assertThat(workflows.jobs())
          .filteredOn(job ->
              job.runs().stream()
                  .anyMatch(
                      run -> run.startsWith("./gradlew gate") && !run.contains("-PpitestBase")))
          .isNotEmpty()
          .allSatisfy(job -> assertThat(job.fetchDepth()).as(job.where()).isEqualTo("0"));
    }

    @Test
    void aJobBuildsTheNativeBinaryAndRunsItAgainstTheJvmDistribution() {
      assertThat(workflows.jobs())
          .flatExtracting(Workflows.Job::runs)
          .anyMatch(
              run -> run.contains(":cli:nativeCompile") && run.contains(":cli:nativeSmokeTest"));
    }
  }

  @Nested
  class Release {

    @Test
    void releaseWorkflowPublishesOnlyAfterItsGateJob() {
      assertThat(workflows.jobs())
          .filteredOn(job -> "release.yml".equals(job.file()))
          .filteredOn(job -> !job.runs().contains("./gradlew gate"))
          .isNotEmpty()
          .allSatisfy(job -> assertThat(job.upstream()).as(job.where()).contains("gate"));
    }

    @Test
    void releaseWorkflowScanStepStopsTheBuildOnAnyFinding() {
      assertThat(workflows.jobs())
          .filteredOn(job -> "release.yml".equals(job.file()))
          .isNotEmpty()
          .allSatisfy(job -> {
            assertThat(job.continueOnError()).as(job.where()).isEmpty();
            assertThat(job.steps())
                .as(job.where())
                .allSatisfy(step -> {
                  assertThat(step.continueOnError()).isEmpty();
                  assertThat(step.run()).doesNotContain("|| true");
                  assertThat(step.with()).doesNotContainEntry("fail-on-vuln", "false");
                });
          })
          .filteredOn(job -> job.runs().stream().anyMatch(run -> run.contains("gh release create")))
          .singleElement()
          .satisfies(publish ->
              assertThat(workflows.jobs())
                  .filteredOn(job -> "release.yml".equals(job.file()))
                  .filteredOn(job -> publish.upstream().contains(job.id()))
                  .flatExtracting(Workflows.Job::steps)
                  .anySatisfy(step -> {
                    assertThat(step.uses())
                        .startsWith("google/osv-scanner-action/osv-scanner-action@");
                    assertThat(step.with().get("scan-args")).contains("hodos.cdx.json");
                  }));
    }

    @Test
    void everyReleaseAssetHasItsChecksumAndProvenanceStep() {
      assertThat(workflows.jobs())
          .filteredOn(job -> "release.yml".equals(job.file()))
          .filteredOn(job -> job.runs().stream().anyMatch(run -> run.contains("gh release create")))
          .singleElement()
          .extracting(Workflows.Job::steps)
          .asInstanceOf(InstanceOfAssertFactories.list(Workflows.JobStep.class))
          .anySatisfy(step -> {
            assertThat(step.uses()).startsWith("actions/download-artifact@");
            assertThat(step.with())
                .containsEntry("path", "assets")
                .doesNotContainKeys("name", "pattern");
          })
          .anySatisfy(step -> assertThat(step.run()).contains("sha256sum assets/*"))
          .anySatisfy(step -> {
            assertThat(step.id()).isEqualTo("provenance");
            assertThat(step.uses()).startsWith("actions/attest@");
            assertThat(step.with())
                .containsEntry("subject-path", "assets/*")
                .doesNotContainKey("sbom-path");
          })
          .anySatisfy(step -> {
            assertThat(step.id()).isEqualTo("sbom");
            assertThat(step.uses()).startsWith("actions/attest@");
            assertThat(step.with()).containsEntry("sbom-path", "assets/hodos.cdx.json");
          })
          .anySatisfy(step ->
              assertThat(step.env().values())
                  .contains(
                      "${{ steps.provenance.outputs.bundle-path }}",
                      "${{ steps.sbom.outputs.bundle-path }}"))
          .anySatisfy(
              step -> assertThat(step.run()).contains("gh release create").contains("assets/*"));
    }
  }

  @Nested
  class Pages {

    @Test
    void pagesJobDeploysOnlyOnPushToMainAfterTheGateJob() {
      assertThat(workflows.jobs())
          .filteredOn(job ->
              job.steps().stream()
                  .anyMatch(step -> step.uses().startsWith("actions/deploy-pages@")))
          .singleElement()
          .satisfies(pages -> assertThat(pages.upstream()).contains("gate", "site"));
      assertThat(workflows.jobs())
          .filteredOn(job -> "site".equals(job.id()))
          .singleElement()
          .satisfies(site -> {
            assertThat(site.upstream()).contains("gate");
            assertThat(site.condition())
                .contains("github.event_name == 'push'")
                .contains("github.ref == 'refs/heads/main'");
          });
    }

    @Test
    void siteArtifactIsTheSiteFolder() {
      assertThat(workflows.jobs())
          .flatExtracting(Workflows.Job::steps)
          .filteredOn(step -> step.uses().startsWith("actions/upload-pages-artifact@"))
          .singleElement()
          .satisfies(step -> assertThat(step.with()).containsEntry("path", "site"));
    }

    @Test
    void onlyThePagesJobsHoldPagesWritePermission() {
      assertThat(workflows.jobs())
          .filteredOn(job -> "write".equals(job.permissions().get("pages")))
          .extracting(Workflows.Job::id)
          .containsExactlyInAnyOrder("site", "pages");
    }

    @Test
    void siteJobDeletesEveryPagesDeploymentButTheNewestWithTheDeploymentsWritePermission() {
      assertThat(workflows.jobs())
          .filteredOn(job -> "site".equals(job.id()))
          .singleElement()
          .satisfies(site -> {
            assertThat(site.permissions()).containsEntry("deployments", "write");
            assertThat(site.runs())
                .anySatisfy(run ->
                    assertThat(run)
                        .contains("deployments?environment=github-pages")
                        .contains(".[1:][]")
                        .contains("-f state=inactive")
                        .contains("-X DELETE"));
          });
    }

    @Test
    void onlyTheSiteJobHoldsTheDeploymentsWritePermission() {
      assertThat(workflows.jobs())
          .filteredOn(job -> "write".equals(job.permissions().get("deployments")))
          .extracting(Workflows.Job::id)
          .containsExactly("site");
    }
  }
}
