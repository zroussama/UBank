# PowerShell script to add namespaces to Jackson XML annotations
# This script adds namespace parameters to @JacksonXmlProperty annotations

$filePath = "c:\UBank\corebanking\src\main\java\com\banking\core\service\impl\Iso20022Service.java"
$content = Get-Content $filePath -Raw

# Define namespace constants
$NAMESPACE_PAIN001 = "NAMESPACE_PAIN001"
$NAMESPACE_PAIN002 = "NAMESPACE_PAIN002"
$NAMESPACE_CAMT053 = "NAMESPACE_CAMT053"

# Track which section we're in based on line numbers and class names
# Lines 212-318: pain.001 classes (Document, CstmrCdtTrfInitn, etc.)
# Lines 319-394: camt.053 classes (DocumentCamt, BkToCstmrStmt, etc.)
# Lines 395-460: pain.002 classes (DocumentPain002, CstmrPmtStsRpt, etc.)

# Strategy: Process line by line, track current namespace context
$lines = $content -split "`r?`n"
$currentNamespace = $null
$outputLines = @()
$lineNumber = 0

foreach ($line in $lines) {
    $lineNumber++
    
    # Detect namespace context based on class definitions
    if ($line -match 'class Document\s*\{' -and $lineNumber -lt 320) {
        $currentNamespace = $NAMESPACE_PAIN001
        Write-Host "Line $lineNumber : Entering pain.001 section"
    }
    elseif ($line -match 'class DocumentCamt\s*\{') {
        $currentNamespace = $NAMESPACE_CAMT053
        Write-Host "Line $lineNumber : Entering camt.053 section"
    }
    elseif ($line -match 'class DocumentPain002\s*\{') {
        $currentNamespace = $NAMESPACE_PAIN002
        Write-Host "Line $lineNumber : Entering pain.002 section"
    }
    
    # Replace @JacksonXmlProperty annotations that don't have namespace
    if ($line -match '@JacksonXmlProperty\(localName = "([^"]+)"\)' -and $currentNamespace) {
        $localName = $matches[1]
        $newLine = $line -replace '@JacksonXmlProperty\(localName = "([^"]+)"\)', "@JacksonXmlProperty(localName = `"`$1`", namespace = $currentNamespace)"
        Write-Host "Line $lineNumber : Adding $currentNamespace to $localName"
        $outputLines += $newLine
    }
    # Also handle @JacksonXmlProperty with isAttribute
    elseif ($line -match '@JacksonXmlProperty\(isAttribute = true\)' -and $currentNamespace) {
        # Don't add namespace to attributes
        $outputLines += $line
    }
    else {
        $outputLines += $line
    }
}

# Write back to file
$outputContent = $outputLines -join "`r`n"
Set-Content -Path $filePath -Value $outputContent -NoNewline

Write-Host "`nNamespace addition complete!"
Write-Host "Modified file: $filePath"
