# Environment Configuration Setup

This guide explains how to set up environment variables and secrets for the Librobase analytics system.

## 🔐 Security Overview

The analytics system uses a configuration-based approach to manage sensitive data like API keys, Firebase credentials, and feature flags. This ensures that:

- **Secrets are not committed to version control**
- **Configuration can be easily changed per environment**
- **Sensitive data is properly masked and protected**

## 📁 Configuration Files

### 1. Main Configuration File
- **Location**: `app/src/main/assets/config.properties`
- **Purpose**: Contains all environment-specific configuration
- **Status**: ❌ **NOT COMMITTED** to version control (added to .gitignore)

### 2. Template File
- **Location**: `app/src/main/assets/config.properties.template`
- **Purpose**: Template with placeholder values
- **Status**: ✅ **COMMITTED** to version control

## 🚀 Setup Instructions

### Step 1: Copy the Template
```bash
# Copy the template to create your actual config file
cp app/src/main/assets/config.properties.template app/src/main/assets/config.properties
```

### Step 2: Configure Firebase
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project or select existing project
3. Add your Android app to the project
4. Download `google-services.json` and place it in the `app/` directory
5. Update the config.properties with your Firebase values:

```properties
# Firebase Configuration
firebase.project.id=your-actual-project-id
firebase.api.key=your-actual-api-key
firebase.app.id=your-actual-app-id
firebase.storage.bucket=your-actual-storage-bucket
```

### Step 3: Configure Analytics Settings
```properties
# Analytics Configuration
analytics.enabled=true
analytics.debug.mode=false
analytics.session.timeout.minutes=30
analytics.max.events.per.session=1000
```

### Step 4: Configure Privacy Settings
```properties
# Privacy Settings
privacy.mask.sensitive.data=true
privacy.exclude.login.screens=true
privacy.data.retention.days=30
privacy.anonymize.data=true
```

### Step 5: Configure Feature Flags
```properties
# Feature Flags
feature.session.replay=true
feature.error.tracking=true
feature.user.identification=true
feature.navigation.tracking=true
```

## 🔧 Configuration Options

### Firebase Configuration
| Property | Description | Example |
|----------|-------------|---------|
| `firebase.project.id` | Your Firebase project ID | `my-app-12345` |
| `firebase.api.key` | Firebase API key | `AIzaSyC...` |
| `firebase.app.id` | Firebase app ID | `1:123456789:android:abcdef` |
| `firebase.storage.bucket` | Firebase storage bucket | `my-app-12345.appspot.com` |

### Analytics Configuration
| Property | Description | Default | Options |
|----------|-------------|---------|---------|
| `analytics.enabled` | Enable/disable analytics | `true` | `true`, `false` |
| `analytics.debug.mode` | Enable debug logging | `false` | `true`, `false` |
| `analytics.session.timeout.minutes` | Session timeout in minutes | `30` | Any positive integer |
| `analytics.max.events.per.session` | Max events per session | `1000` | Any positive integer |

### Privacy Configuration
| Property | Description | Default | Options |
|----------|-------------|---------|---------|
| `privacy.mask.sensitive.data` | Mask sensitive data | `true` | `true`, `false` |
| `privacy.exclude.login.screens` | Exclude login screens | `true` | `true`, `false` |
| `privacy.data.retention.days` | Data retention period | `30` | Any positive integer |
| `privacy.anonymize.data` | Anonymize user data | `true` | `true`, `false` |

### Feature Flags
| Property | Description | Default | Options |
|----------|-------------|---------|---------|
| `feature.session.replay` | Enable session replay | `true` | `true`, `false` |
| `feature.error.tracking` | Enable error tracking | `true` | `true`, `false` |
| `feature.user.identification` | Enable user identification | `true` | `true`, `false` |
| `feature.navigation.tracking` | Enable navigation tracking | `true` | `true`, `false` |

## 🌍 Environment-Specific Configurations

### Development Environment
```properties
analytics.debug.mode=true
development.mode=true
debug.analytics.logs=true
```

### Production Environment
```properties
analytics.debug.mode=false
development.mode=false
debug.analytics.logs=false
privacy.mask.sensitive.data=true
```

### Testing Environment
```properties
analytics.enabled=false
analytics.debug.mode=true
development.mode=true
```

## 🔒 Security Best Practices

### 1. Never Commit Secrets
- ✅ `config.properties.template` - Safe to commit
- ❌ `config.properties` - Never commit (in .gitignore)
- ❌ `google-services.json` - Never commit (in .gitignore)

### 2. Use Environment Variables (Alternative)
For CI/CD environments, you can also use environment variables:

```bash
export FIREBASE_PROJECT_ID="your-project-id"
export FIREBASE_API_KEY="your-api-key"
export ANALYTICS_ENABLED="true"
```

### 3. Rotate Keys Regularly
- Rotate Firebase API keys periodically
- Update configuration files when keys change
- Monitor for unauthorized access

### 4. Validate Configuration
The `ConfigManager` automatically validates critical configuration values:

```kotlin
val configManager = ConfigManager(context)
if (!configManager.validateConfig()) {
    Log.w("Config", "Configuration validation failed")
}
```

## 🐛 Troubleshooting

### Configuration Not Loading
1. Check that `config.properties` exists in `app/src/main/assets/`
2. Verify file format (no spaces around `=`)
3. Check logs for configuration loading errors

### Firebase Not Working
1. Verify `google-services.json` is in the `app/` directory
2. Check Firebase project configuration
3. Ensure API keys are correct in `config.properties`

### Analytics Not Tracking
1. Check `analytics.enabled=true` in config
2. Verify Firebase Analytics is enabled in Firebase Console
3. Check network connectivity
4. Review debug logs if `analytics.debug.mode=true`

## 📝 Example Complete Configuration

```properties
# Firebase Configuration
firebase.project.id=librobase-prod-12345
firebase.api.key=AIzaSyC1234567890abcdefghijklmnopqrstuvwxyz
firebase.app.id=1:123456789:android:abcdef1234567890
firebase.storage.bucket=librobase-prod-12345.appspot.com

# Analytics Configuration
analytics.enabled=true
analytics.debug.mode=false
analytics.session.timeout.minutes=30
analytics.max.events.per.session=1000

# Privacy Settings
privacy.mask.sensitive.data=true
privacy.exclude.login.screens=true
privacy.data.retention.days=30
privacy.anonymize.data=true

# Development Settings
debug.analytics.logs=false
development.mode=false

# Feature Flags
feature.session.replay=true
feature.error.tracking=true
feature.user.identification=true
feature.navigation.tracking=true
```

## 🔄 Updating Configuration

To update configuration:

1. Edit `app/src/main/assets/config.properties`
2. Restart the app to load new configuration
3. Test the changes in debug mode first
4. Deploy to production when ready

## 📞 Support

If you encounter issues with configuration:

1. Check the logs for configuration errors
2. Verify all required properties are set
3. Test with default values first
4. Contact the development team for assistance

Remember: **Never commit your actual `config.properties` file to version control!**

