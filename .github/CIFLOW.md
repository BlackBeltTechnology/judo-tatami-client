# Development Version and Branch Handling

## Branches

The project follows [GitFlow](https://www.atlassian.com/git/tutorials/comparing-workflows/gitflow-workflow) for version management and branching.

| Branch Pattern | Purpose |
|----------------|---------|
| `develop` | Main development branch — latest sources for the active version |
| `feature/JNG-NUMBER_short_summary` | Feature branches based on `develop` |
| `(release/)X.Y.Z` | Release branches (`release/` prefix reserved for CI) |
| `bugfix/JNG-NUMBER_short_summary` | Bug fixes based on release branches; must be applied forward to newer versions |
| `support/JNG-NUMBER_short_summary` | Support branches based on release branches |
| `master` | Latest released sources of the active version |

```mermaid
gitGraph
    commit id: "init"
    branch develop
    checkout develop
    commit id: "dev-1"
    branch feature/JNG-1
    commit id: "feat-1"
    commit id: "feat-2"
    checkout develop
    merge feature/JNG-1
    commit id: "dev-2"
    branch release/1.0-beta1
    commit id: "rc-1"
    branch bugfix/JNG-4
    commit id: "fix-1"
    checkout release/1.0-beta1
    merge bugfix/JNG-4
    checkout develop
    merge release/1.0-beta1
    checkout master
    merge release/1.0-beta1
```

## Version Numbers

Version numbers follow semantic versioning with these rules:

| Scenario | Version change |
|----------|---------------|
| Start a `feature/` branch | No version change |
| Start a release branch from `develop` | 2nd number incremented on `develop` |
| Start a `bugfix/` branch | No version change (applied to release branch before merge to master) |
| Start a `support/` branch | 3rd number incremented (minor changes for a previous release) |
| Start a `hotfix/` branch | 4th number incremented (applied to both release and master) |

## GitHub Actions Workflows

The CI/CD pipeline consists of several interconnected GitHub Actions workflows.

### build.yml — Main Build Pipeline

This is the primary workflow. It triggers on pushes to `develop` and on pull requests targeting `develop`, `master`, `increment/*`, or `release/*` branches.

```mermaid
flowchart TD
    A[Push to develop / PR to develop, master, increment/*, release/*] --> B{Base branch?}
    B -->|master, release/*| C[Version from pom.xml<br/>without -SNAPSHOT]
    B -->|develop, increment/*| D[Version: major.minor.qualifier.date_commitId_branchName]
    C --> E[Build & Deploy to Nexus]
    D --> E
    E --> F[Create git tag v&lt;version&gt;]
    F --> G{Base branch?}
    G -->|increment/*, release/*| H[Create merge-pr/&lt;version&gt; tag]
    H --> I[Triggers merge-pr-tagged.yml]
    G -->|develop| J[Build changelog]
    J --> K[Create GitHub prerelease]
```

### merge-pr-tagged.yml — PR Merge Handler

Triggered when a `merge-pr/*` tag is pushed. Routes the merge based on version format.

```mermaid
flowchart TD
    A[Push on merge-pr/* tag] --> B[Extract version from tag]
    B --> C{Version format?}
    C -->|major.minor.qualifier| D[Merge PR to master]
    D --> E[Triggers create-release-on-master.yml]
    C -->|other| F[Squash PR to develop]
    F --> G[Triggers build.yml]
    B --> H[Delete merge-pr/* tag]
```

### create-release-on-master.yml — Release Publisher

Triggered on pushes to `master`. Creates a final GitHub release with changelog.

```mermaid
flowchart LR
    A[Push to master] --> B[Get version from tag]
    B --> C[Build changelog]
    C --> D[Create GitHub release]
```

### release.yml — Manual Release Trigger

Manually triggered with a version parameter. Creates PRs for both the release and the next development version.

```mermaid
flowchart TD
    A[Manual trigger with version] --> B{Version = 'auto'?}
    B -->|Yes| C[Version from pom.xml<br/>without -SNAPSHOT]
    B -->|No| D[Use given version]
    C --> E[Set next version = qualifier + 1]
    D --> E
    E --> F[Create PR on master with release version]
    E --> G[Create PR on develop with next version]
    F --> H[Triggers build.yml]
    G --> I[Triggers build.yml]
```

## Development Rules

> **Important:** There is no commit without a ticket number. Every pull request and commit must reference a `JNG-xxx` JIRA ticket.

Issue tracking: [JIRA Dashboard](https://blackbelt.atlassian.net/jira/dashboards)
