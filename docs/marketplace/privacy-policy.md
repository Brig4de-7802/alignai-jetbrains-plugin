# AlignAI Privacy Policy

**Last updated**: 2026-05-12

## Overview

AlignAI is a JetBrains IDE plugin that performs AI-powered code review using your own Anthropic API key (BYOK — Bring Your Own Key). This document describes how AlignAI handles your data.

## Data we collect

**We collect nothing.** AlignAI does not run any backend service. There is no telemetry, analytics, crash reporting, or usage tracking sent to the plugin author.

## Data the plugin transmits

When you invoke an AlignAI review action, the plugin sends the following to **Anthropic's API** (`api.anthropic.com`) and nowhere else:

- The contents of the file or git diff you are reviewing
- The contents of your project's rule file (`CLAUDE.md`, `AGENTS.md`, or the path you configured)
- Standard Anthropic API metadata (model name, max_tokens, system/user role markers)
- Your Anthropic API key (sent as the `x-api-key` HTTP header)

No other servers, third parties, or analytics endpoints are contacted. The plugin does not send code anywhere except Anthropic.

Anthropic's handling of API requests is governed by Anthropic's own terms and privacy policy: <https://www.anthropic.com/legal/privacy>.

## API key storage

Your Anthropic API key is stored locally on your machine using JetBrains' built-in **PasswordSafe** (the same encrypted credentials store used by JetBrains products for SSH passphrases, database passwords, etc.). It is never written to plaintext files or transmitted to anyone other than Anthropic.

To delete your stored key, open `Settings → Tools → AlignAI`, clear the "Anthropic API key" field, and click Apply. This calls `PasswordSafe.clearApiKey()` internally.

## Logs

The plugin writes errors and status messages to the IDE's standard log file (`idea.log`). These logs stay on your machine. They may contain:

- HTTP status codes from Anthropic API calls
- Error messages from the Anthropic API (which may include short excerpts of the code that triggered the error)
- File paths and line numbers from review findings

If you share an `idea.log` file with anyone for debugging, review its contents first — it may contain code snippets.

## Children's privacy

AlignAI is a developer tool not intended for use by anyone under the age of 13.

## Changes to this policy

We will update this document if the plugin's data handling changes. The current version is always at the URL listed in the plugin's Marketplace page.

## Contact

For privacy questions: open an issue at <https://github.com/Brig4de-7802/alignai-jetbrains-plugin/issues> (primary channel), or email **ajpdtpdtpmtpatwapmp@gmail.com**.
