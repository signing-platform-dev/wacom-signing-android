# Stage 0 repository baseline

**Observed:** 25 August 2026  
**Repository role:** Production Android field signing client for DTH-116-class tablets

- Default branch: `main`
- Baseline commit: `8f47691b267b07cbad624695799ee75a9ce3e9e0`
- Branch protected: **No**
- Open pull requests at baseline: **0**
- Latest `main` CI at observation: **Successful** ([run](https://github.com/signing-platform-dev/wacom-signing-android/actions/runs/32786030901))
- Shared staging during remediation: **Not approved**
- Production changes from this Stage 0 pull request: **None**

## Current blockers

1. Private-repository branch protection/rulesets are unavailable on the organization's current GitHub plan. Upgrade to a plan supporting protection for private repositories before declaring Stage 0 complete.
2. Only `@matetcho-steven` is currently confirmed as a code owner. Add an independent maintainer/team before enforcing independent CODEOWNERS approval.
3. A temporary isolated Release Candidate workflow and environment must be implemented before any Class C/D production release. Production must not become the first integration environment.

## Stage 0 intent

This repository branch adds governance and evidence requirements only. It does not rotate credentials, rewrite history, migrate data, merge to `main`, deploy shared staging, or deploy production.
