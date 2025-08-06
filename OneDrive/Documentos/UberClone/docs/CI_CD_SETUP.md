# CI/CD Pipeline Setup Guide

This document provides detailed instructions for setting up and maintaining the CI/CD pipeline for the RideNow project.

## Overview

The RideNow project uses GitHub Actions for continuous integration and deployment. The pipeline is configured to:

1. Build and test the Android app
2. Lint, validate, and test the website
3. Deploy the Android app and website to various environments
4. Perform security scanning

## Workflow Files

All workflow files are located in the `.github/workflows/` directory:

- `android-ci.yml`: CI for the Android app
- `android-release.yml`: Release process for the Android app
- `web-ci.yml`: CI for the website
- `web-deploy.yml`: Deployment process for the website
- `security-scan.yml`: Security scanning for both components

## Setting Up the Pipeline

### Prerequisites

1. A GitHub repository for the project
2. Admin access to the repository
3. Android keystore for signing the app
4. FTP server for deploying the website (if not using GitHub Pages)

### Step 1: Configure Repository Secrets

1. Go to your GitHub repository
2. Navigate to Settings > Secrets and variables > Actions
3. Add the following secrets:

   **For Android Release:**
   - `SIGNING_KEY`: Base64-encoded Android keystore file
   - `KEY_ALIAS`: Alias of the key in the keystore
   - `KEY_STORE_PASSWORD`: Password for the keystore
   - `KEY_PASSWORD`: Password for the key

   **For Web Deploy:**
   - `FTP_SERVER`: FTP server address
   - `FTP_USERNAME`: FTP username
   - `FTP_PASSWORD`: FTP password
   - `FTP_SERVER_DIR`: Directory on the FTP server

### Step 2: Encode the Android Keystore

To encode your Android keystore file to base64 (required for the `SIGNING_KEY` secret):

```bash
base64 -i your-keystore.jks -o keystore-base64.txt
```

Then copy the contents of `keystore-base64.txt` to the `SIGNING_KEY` secret.

### Step 3: Enable GitHub Pages (Optional)

If you want to deploy the website to GitHub Pages:

1. Go to your GitHub repository
2. Navigate to Settings > Pages
3. Select the `gh-pages` branch as the source
4. Click Save

## Using the Pipeline

### Continuous Integration

The CI workflows (`android-ci.yml` and `web-ci.yml`) run automatically when:

- You push to the main branch
- You create a pull request to the main branch

These workflows build the code, run tests, and report any issues.

### Creating a Release

To create a release:

1. Create and push a new tag:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```

2. The `android-release.yml` workflow will automatically:
   - Build a release APK and AAB
   - Sign the APK
   - Create a GitHub Release with the artifacts

3. Once the GitHub Release is published, the `web-deploy.yml` workflow will automatically deploy the website to production.

### Manual Deployment

You can manually trigger the `web-deploy.yml` workflow from the Actions tab in GitHub to deploy to either staging or production environments.

## Customizing the Pipeline

### Adding a New Workflow

To add a new workflow:

1. Create a new YAML file in the `.github/workflows/` directory
2. Define the workflow using the GitHub Actions syntax
3. Commit and push the file to the repository

### Modifying an Existing Workflow

To modify an existing workflow:

1. Edit the corresponding YAML file in the `.github/workflows/` directory
2. Commit and push the changes to the repository

## Troubleshooting

### Common Issues

1. **Workflow fails with "Permission denied" for gradlew**
   - Ensure the `chmod +x gradlew` step is included in the workflow

2. **Signing fails with "Invalid keystore format"**
   - Check that the keystore is correctly encoded in base64
   - Verify that the keystore password is correct

3. **FTP deployment fails**
   - Check that the FTP credentials are correct
   - Verify that the FTP server is accessible from GitHub Actions

### Viewing Workflow Logs

To view the logs for a workflow run:

1. Go to your GitHub repository
2. Navigate to Actions
3. Click on the workflow run you want to inspect
4. Click on the job you want to view
5. Expand the step that failed to see the logs

## Best Practices

1. **Keep secrets secure**
   - Never commit secrets to the repository
   - Rotate secrets periodically

2. **Test workflows locally**
   - Use [act](https://github.com/nektos/act) to test workflows locally before pushing

3. **Optimize workflow performance**
   - Use caching to speed up builds
   - Only run workflows when necessary by using path filters

4. **Monitor workflow usage**
   - GitHub Actions has usage limits, monitor your usage to avoid hitting them

5. **Document changes**
   - Document any changes to the workflows in the PR description
   - Update this guide if necessary