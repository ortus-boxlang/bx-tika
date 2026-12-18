# ⚡︎ BoxLang Module: Tika MIME Module

```
|:------------------------------------------------------:|
| ⚡︎ B o x L a n g ⚡︎
| Dynamic : Modular : Productive
|:------------------------------------------------------:|
```

<blockquote>
	Copyright Since 2023 by Ortus Solutions, Corp
	<br>
	<a href="https://www.boxlang.io">www.boxlang.io</a> |
	<a href="https://www.ortussolutions.com">www.ortussolutions.com</a>
</blockquote>

<p>&nbsp;</p>

This module enhances BoxLang's MIME type detection by integrating [Apache Tika](https://tika.apache.org/). It overrides the core `FileGetMimeType` built-in function (BIF) so that, in strict mode, a file's MIME type is determined from its **contents** rather than its file extension.

```bash
# For Operating Systems using our Quick Installer.
install-bx-module bx-tika

# Using CommandBox to install for web servers.
box install bx-tika
```

Once installed, the `FileGetMimeType` BIF is enhanced with content-based MIME detection.

## BIF Overview

### `FileGetMimeType( file, [strict=true] )`

Returns the MIME type of a file.

| Argument | Type           | Required | Default | Description                                                                                    |
|----------|----------------|----------|---------|------------------------------------------------------------------------------------------------|
| `file`   | String or File | Yes      | —       | The file path, file object, or URL to detect.                                                  |
| `strict` | Boolean        | No       | `true`  | When `true`, MIME detection is based on file contents. When `false`, the file extension is used. |

#### Strict Mode (Default)

When `strict` is `true` (the default), the module inspects a file's actual contents using Apache Tika to determine its MIME type. This means files are detected correctly even when their extension is wrong, missing, or misleading.

As with the core BIF, strict mode throws an exception when the file:

* does not exist
* is empty
* cannot be read

Unlike the core BIF, strict mode can detect MIME types from HTTP(S) URLs.

#### Non-Strict Mode

When `strict` is `false`, the module delegates to core BoxLang behavior: the MIME type is determined from the file name (extension) alone, even for files that do not exist. URLs are also supported in this mode.

#### Examples

```boxlang
// Content-based detection (strict mode, the default)
mimeType = FileGetMimeType( "/path/to/report.pdf" );
mimeType = FileGetMimeType( "/path/to/report.pdf", true );

// Extension-based detection (core BoxLang behavior)
mimeType = FileGetMimeType( "/path/to/report.pdf", false );

// Detect a URL by name (non-strict mode only)
mimeType = FileGetMimeType( "https://example.com/document.pdf", false );
```

If no MIME type can be determined, `application/octet-stream` is returned.

----

## Ortus Sponsors

BoxLang is a professional open-source project and it is completely funded by the [community](https://patreon.com/ortussolutions) and [Ortus Solutions, Corp](https://www.ortussolutions.com). Ortus Patreons get many benefits like a cfcasts account, a FORGEBOX Pro account and so much more. If you are interested in becoming a sponsor, please visit our patronage page: [https://patreon.com/ortussolutions](https://patreon.com/ortussolutions)

### THE DAILY BREAD

> "I am the way, and the truth, and the life; no one comes to the Father, but by me (JESUS)" Jn 14:1-12
