# CI/CD Pipeline for UberClone Project

This directory contains GitHub Actions workflow files that implement a comprehensive CI/CD pipeline for both the Android and web components of the UberClone project.

## Workflow Files

### Android CI (`android-ci.yml`)

This workflow runs on every push and pull request to the main branch that affects Android-related files. It:

- Builds the Android app
- Runs unit tests
- Generates a debug APK
- Uploads build artifacts

### Web CI (`web-ci.yml`)

This workflow runs on every push and pull request to the main branch that affects website-related files. It:

- Lints and validates HTML
- Runs JavaScript and CSS tests
- Deploys to GitHub Pages for preview (on main branch)

### Android Release (`android-release.yml`)

This workflow runs when a new tag is pushed (e.g., `v1.0.0`). It:

- Builds a release APK and AAB (Android App Bundle)
- Signs the release APK
- Creates a GitHub Release with the artifacts

### Web Deploy (`web-deploy.yml`)

This workflow runs when a GitHub Release is published or manually triggered. It:

- Optimizes website assets (minifies CSS and JS)
- Deploys to GitHub Pages (staging) or production server via FTP

## Required Secrets

To use these workflows, you need to configure the following secrets in your GitHub repository:

### For Android Release

- `SIGNING_KEY`: Base64-encoded Android keystore file
- `KEY_ALIAS`: Alias of the key in the keystore
- `KEY_STORE_PASSWORD`: Password for the keystore
- `KEY_PASSWORD`: Password for the key

### For Web Deploy

- `FTP_SERVER`: FTP server address
- `FTP_USERNAME`: FTP username
- `FTP_PASSWORD`: FTP password
- `FTP_SERVER_DIR`: Directory on the FTP server

## How to Use

### Creating a Release

1. Create and push a new tag:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```

2. The Android Release workflow will automatically run and create a GitHub Release with the APK and AAB.

3. Once the GitHub Release is published, the Web Deploy workflow will automatically deploy the website to production.

### Manual Deployment

You can manually trigger the Web Deploy workflow from the Actions tab in GitHub to deploy to either staging or production environments.

## Best Practices

- Always run tests locally before pushing to the repository
- Use semantic versioning for tags (e.g., v1.0.0, v1.1.0, etc.)
- Review workflow runs in the Actions tab to ensure everything is working as expected
- Keep secrets secure and rotate them periodically