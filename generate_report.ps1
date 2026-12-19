# Generator script for Travel & Tourism Management System PBL Report
param(
    [string]$OutputPath = "Travel_and_Tourism_Management_System_PBL_Report.docx"
)

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$tempDir = Join-Path $env:TEMP ("docx_gen_" + [System.Guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path (Join-Path $tempDir "_rels") | Out-Null
New-Item -ItemType Directory -Path (Join-Path $tempDir "word\_rels") | Out-Null

function Escape-Xml([string]$str) {
    if ([string]::IsNullOrEmpty($str)) { return "" }
    return $str.Replace("&", "&amp;").Replace("<", "&lt;").Replace(">", "&gt;").Replace('"', "&quot;").Replace("'", "&apos;")
}

# [Content_Types].xml
$contentTypes = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
</Types>'
[System.IO.File]::WriteAllText((Join-Path $tempDir "[Content_Types].xml"), $contentTypes, [System.Text.Encoding]::UTF8)

# _rels/.rels
$rels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>'
[System.IO.File]::WriteAllText((Join-Path $tempDir "_rels\.rels"), $rels, [System.Text.Encoding]::UTF8)

# word/_rels/document.xml.rels
$docRels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>'
[System.IO.File]::WriteAllText((Join-Path $tempDir "word\_rels\document.xml.rels"), $docRels, [System.Text.Encoding]::UTF8)

# word/styles.xml
$stylesXml = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:docDefaults>
    <w:rPrDefault>
      <w:rPr>
        <w:rFonts w:ascii="Calibri" w:hAnsi="Calibri" w:eastAsia="Calibri" w:cs="Calibri"/>
        <w:sz w:val="23"/>
        <w:szCs w:val="23"/>
        <w:color w:val="222222"/>
      </w:rPr>
    </w:rPrDefault>
    <w:pPrDefault>
      <w:pPr>
        <w:spacing w:line="276" w:lineRule="auto" w:after="140"/>
      </w:pPr>
    </w:pPrDefault>
  </w:docDefaults>
</w:styles>'
[System.IO.File]::WriteAllText((Join-Path $tempDir "word\styles.xml"), $stylesXml, [System.Text.Encoding]::UTF8)

$sb = New-Object System.Text.StringBuilder
[void]$sb.Append('<?xml version="1.0" encoding="UTF-8" standalone="yes"?>')
[void]$sb.Append('<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">')
[void]$sb.Append('<w:body>')

function Add-P {
    param(
        [string]$Text = "",
        [int]$SizeHalfPt = 23,
        [bool]$Bold = $false,
        [bool]$Italic = $false,
        [string]$Align = "left", # left, center, right, both
        [int]$SpaceBefore = 0,
        [int]$SpaceAfter = 140,
        [string]$Color = "222222",
        [string]$Font = "Calibri"
    )
    $escaped = Escape-Xml $Text
    $bTag = if ($Bold) { "<w:b/><w:bCs/>" } else { "" }
    $iTag = if ($Italic) { "<w:i/><w:iCs/>" } else { "" }
    $p = "<w:p><w:pPr><w:jc w:val=""$Align""/><w:spacing w:before=""$SpaceBefore"" w:after=""$SpaceAfter""/></w:pPr><w:r><w:rPr><w:rFonts w:ascii=""$Font"" w:hAnsi=""$Font""/><w:sz w:val=""$SizeHalfPt""/><w:szCs w:val=""$SizeHalfPt""/><w:color w:val=""$Color""/>$bTag$iTag</w:rPr><w:t xml:space=""preserve"">$escaped</w:t></w:r></w:p>"
    [void]$sb.Append($p)
}

function Add-H1 {
    param([string]$Text)
    Add-P -Text $Text -SizeHalfPt 32 -Bold $true -Color "1B365D" -SpaceBefore 280 -SpaceAfter 140 -Align "left"
}

function Add-H2 {
    param([string]$Text)
    Add-P -Text $Text -SizeHalfPt 26 -Bold $true -Color "2C3E50" -SpaceBefore 220 -SpaceAfter 100 -Align "left"
}

function Add-H3 {
    param([string]$Text)
    Add-P -Text $Text -SizeHalfPt 24 -Bold $true -Italic $true -Color "34495E" -SpaceBefore 160 -SpaceAfter 80 -Align "left"
}

function Add-Body {
    param([string]$Text, [bool]$Bold=$false, [bool]$Italic=$false)
    Add-P -Text $Text -SizeHalfPt 23 -Bold $Bold -Italic $Italic -Align "both" -SpaceAfter 130
}

function Add-PageBreak {
    [void]$sb.Append('<w:p><w:r><w:br w:type="page"/></w:r></w:p>')
}

function Add-CodeBlock {
    param([string]$Code)
    $lines = $Code -split "`r?`n"
    foreach ($line in $lines) {
        $escaped = Escape-Xml $line
        $p = "<w:p><w:pPr><w:pBdr><w:left w:val=""single"" w:sz=""12"" w:space=""6"" w:color=""1B365D""/></w:pBdr><w:shd w:val=""clear"" w:color=""auto"" w:fill=""F4F6F9""/><w:spacing w:line=""240"" w:lineRule=""auto"" w:after=""40""/><w:ind w:left=""240"" w:right=""240""/></w:pPr><w:r><w:rPr><w:rFonts w:ascii=""Consolas"" w:hAnsi=""Consolas""/><w:sz w:val=""19""/><w:szCs w:val=""19""/><w:color w:val=""1A252F""/></w:rPr><w:t xml:space=""preserve"">$escaped</w:t></w:r></w:p>"
        [void]$sb.Append($p)
    }
}

function Add-Table {
    param(
        [array]$Headers,
        [array]$Rows,
        [array]$Widths = @() # e.g. @(2000, 4000, 3360) total ~ 9360
    )
    $tbl = '<w:tbl><w:tblPr><w:tblW w:w="9360" w:type="dxa"/><w:tblBorders><w:top w:val="single" w:sz="6" w:space="0" w:color="BDC3C7"/><w:left w:val="single" w:sz="6" w:space="0" w:color="BDC3C7"/><w:bottom w:val="single" w:sz="6" w:space="0" w:color="BDC3C7"/><w:right w:val="single" w:sz="6" w:space="0" w:color="BDC3C7"/><w:insideH w:val="single" w:sz="4" w:space="0" w:color="E2E8F0"/><w:insideV w:val="single" w:sz="4" w:space="0" w:color="E2E8F0"/></w:tblBorders><w:tblCellMar><w:top w:w="120" w:type="dxa"/><w:left w:w="180" w:type="dxa"/><w:bottom w:w="120" w:type="dxa"/><w:right w:w="180" w:type="dxa"/></w:tblCellMar></w:tblPr>'
    [void]$sb.Append($tbl)

    # Header Row
    if ($Headers -and $Headers.Count -gt 0) {
        [void]$sb.Append('<w:tr><w:trPr><w:tblHeader/></w:trPr>')
        for ($i = 0; $i -lt $Headers.Count; $i++) {
            $w = if ($Widths.Count -gt $i) { $Widths[$i] } else { [int](9360 / $Headers.Count) }
            $hText = Escape-Xml $Headers[$i]
            $tc = "<w:tc><w:tcPr><w:tcW w:w=""$w"" w:type=""dxa""/><w:shd w:val=""clear"" w:color=""auto"" w:fill=""1B365D""/><w:vAlign w:val=""center""/></w:tcPr><w:p><w:pPr><w:jc w:val=""left""/><w:spacing w:after=""40""/></w:pPr><w:r><w:rPr><w:rFonts w:ascii=""Calibri"" w:hAnsi=""Calibri""/><w:sz w:val=""21""/><w:b/><w:color w:val=""FFFFFF""/></w:rPr><w:t xml:space=""preserve"">$hText</w:t></w:r></w:p></w:tc>"
            [void]$sb.Append($tc)
        }
        [void]$sb.Append('</w:tr>')
    }

    # Data Rows
    for ($r = 0; $r -lt $Rows.Count; $r++) {
        $row = $Rows[$r]
        $fill = if ($r % 2 -eq 1) { ' fill="F8FAFC"' } else { '' }
        [void]$sb.Append('<w:tr>')
        for ($c = 0; $c -lt $row.Count; $c++) {
            $w = if ($Widths.Count -gt $c) { $Widths[$c] } else { [int](9360 / $row.Count) }
            $val = Escape-Xml $row[$c]
            $tc = "<w:tc><w:tcPr><w:tcW w:w=""$w"" w:type=""dxa""/><w:shd w:val=""clear"" w:color=""auto""$fill/><w:vAlign w:val=""center""/></w:tcPr><w:p><w:pPr><w:jc w:val=""left""/><w:spacing w:after=""40""/></w:pPr><w:r><w:rPr><w:rFonts w:ascii=""Calibri"" w:hAnsi=""Calibri""/><w:sz w:val=""21""/><w:color w:val=""222222""/></w:rPr><w:t xml:space=""preserve"">$val</w:t></w:r></w:p></w:tc>"
            [void]$sb.Append($tc)
        }
        [void]$sb.Append('</w:tr>')
    }
    [void]$sb.Append('</w:tbl>')
    Add-P -Text "" -SpaceAfter 120
}

# ----------------- BUILD CONTENT -----------------

# COVER PAGE
Add-P -Text "Travel and Tourism Management System" -SizeHalfPt 44 -Bold $true -Color "1B365D" -Align "center" -SpaceBefore 400 -SpaceAfter 160
Add-P -Text "Project Based Learning (PBL) Report" -SizeHalfPt 28 -Bold $true -Color "2C3E50" -Align "center" -SpaceAfter 100
Add-P -Text "for the course" -SizeHalfPt 24 -Italic $true -Align "center" -SpaceAfter 60
Add-P -Text "Object-Oriented Programming through Java" -SizeHalfPt 28 -Bold $true -Color "1B365D" -Align "center" -SpaceAfter 200

Add-P -Text "BACHELOR OF TECHNOLOGY" -SizeHalfPt 26 -Bold $true -Align "center" -SpaceAfter 60
Add-P -Text "IN" -SizeHalfPt 22 -Bold $true -Align "center" -SpaceAfter 60
Add-P -Text "CSE - CYBER SECURITY" -SizeHalfPt 28 -Bold $true -Color "1B365D" -Align "center" -SpaceAfter 300

Add-P -Text "By" -SizeHalfPt 24 -Italic $true -Align "center" -SpaceAfter 100
Add-P -Text "A. Shiva              (25R11A62D1)" -SizeHalfPt 24 -Bold $true -Align "center" -SpaceAfter 60
Add-P -Text "Chinthamaduku Aditya  (25R11A62E5)" -SizeHalfPt 24 -Bold $true -Align "center" -SpaceAfter 60
Add-P -Text "G. Sidhardha          (25R11A62F7)" -SizeHalfPt 24 -Bold $true -Align "center" -SpaceAfter 300

Add-P -Text "Under the guidance of" -SizeHalfPt 24 -Italic $true -Align "center" -SpaceAfter 60
Add-P -Text "Dr. Chiranjeevi Phaneendra" -SizeHalfPt 26 -Bold $true -Align "center" -SpaceAfter 40
Add-P -Text "Associate Professor, Department of CSE-Cyber Security" -SizeHalfPt 22 -Align "center" -SpaceAfter 400

Add-P -Text "[ COLLEGE LOGO ]" -SizeHalfPt 22 -Bold $true -Color "7F8C8D" -Align "center" -SpaceAfter 300

Add-P -Text "Department of CSE-CYBER SECURITY" -SizeHalfPt 24 -Bold $true -Align "center" -SpaceAfter 40
Add-P -Text "Accredited by NBA" -SizeHalfPt 22 -Italic $true -Align "center" -SpaceAfter 60
Add-P -Text "Geethanjali College of Engineering and Technology" -SizeHalfPt 26 -Bold $true -Color "1B365D" -Align "center" -SpaceAfter 40
Add-P -Text "(UGC Autonomous)" -SizeHalfPt 22 -Align "center" -SpaceAfter 40
Add-P -Text "(Affiliated to J.N.T.U.H, Approved by AICTE, New Delhi)" -SizeHalfPt 20 -Align "center" -SpaceAfter 40
Add-P -Text "Cheeryal (V), Keesara (M), Medchal Dist. - 501 301" -SizeHalfPt 20 -Align "center" -SpaceAfter 60
Add-P -Text "A.Y 2026-27 (Sem-I)" -SizeHalfPt 22 -Bold $true -Align "center" -SpaceAfter 100

Add-PageBreak

# CERTIFICATE PAGE
Add-P -Text "Geethanjali College of Engineering & Technology" -SizeHalfPt 24 -Bold $true -Color "1B365D" -Align "center" -SpaceAfter 40
Add-P -Text "(UGC Autonomous)" -SizeHalfPt 20 -Align "center" -SpaceAfter 40
Add-P -Text "(Affiliated to JNTUH, Approved by AICTE, New Delhi)" -SizeHalfPt 20 -Align "center" -SpaceAfter 40
Add-P -Text "Cheeryal (V), Keesara(M), Medchal Dist. - 501 301" -SizeHalfPt 20 -Align "center" -SpaceAfter 60
Add-P -Text "DEPARTMENT OF CSE-CYBER SECURITY" -SizeHalfPt 24 -Bold $true -Align "center" -SpaceAfter 40
Add-P -Text "Accredited by NBA" -SizeHalfPt 20 -Italic $true -Align "center" -SpaceAfter 160

Add-P -Text "[ COLLEGE LOGO ]" -SizeHalfPt 20 -Color "7F8C8D" -Align "center" -SpaceAfter 200

Add-P -Text "CERTIFICATE" -SizeHalfPt 32 -Bold $true -Color "1B365D" -Align "center" -SpaceAfter 240

Add-Body "This is to certify that the Project-Based Learning (PBL) report entitled ""Travel and Tourism Management System"" has been carried out by A. Shiva (25R11A62D1), Chinthamaduku Aditya (25R11A62E5), and G. Sidhardha (25R11A62F7), of II Year I Semester, B. Tech in CSE-CYBER SECURITY, during the academic year 2026-2027, under the guidance of Dr. Chiranjeevi Phaneendra, Associate Professor, Department of CSE-Cyber Security. This work is submitted in partial fulfilment of the requirements for the Project-Based Learning (PBL) component of the course Object-Oriented Programming through Java."

Add-P -Text "" -SpaceAfter 600

# Guide & HOD table layout
Add-Table -Headers @("Project Guide", "Head of the Department") -Rows @(
    @("Dr. Chiranjeevi Phaneendra`nAssociate Professor`nDepartment of CSE-Cyber Security", "Dr. K. Krishna Jyothi`nHead of Department`nDepartment of CSE-Cyber Security")
) -Widths @(4680, 4680)

Add-PageBreak

# DECLARATION PAGE
Add-P -Text "Geethanjali College of Engineering & Technology" -SizeHalfPt 24 -Bold $true -Color "1B365D" -Align "center" -SpaceAfter 40
Add-P -Text "(UGC Autonomous)" -SizeHalfPt 20 -Align "center" -SpaceAfter 40
Add-P -Text "(Affiliated to JNTUH, Approved by AICTE, New Delhi)" -SizeHalfPt 20 -Align "center" -SpaceAfter 40
Add-P -Text "Cheeryal (V), Keesara(M), Medchal Dist. - 501 301" -SizeHalfPt 20 -Align "center" -SpaceAfter 60
Add-P -Text "DEPARTMENT OF CSE-CYBER SECURITY" -SizeHalfPt 24 -Bold $true -Align "center" -SpaceAfter 40
Add-P -Text "Accredited by NBA" -SizeHalfPt 20 -Italic $true -Align "center" -SpaceAfter 160

Add-P -Text "[ COLLEGE LOGO ]" -SizeHalfPt 20 -Color "7F8C8D" -Align "center" -SpaceAfter 200

Add-P -Text "DECLARATION BY THE CANDIDATE" -SizeHalfPt 30 -Bold $true -Color "1B365D" -Align "center" -SpaceAfter 240

Add-Body "We hereby declare that the Project-Based Learning (PBL) report entitled ""Travel and Tourism Management System"" submitted to the Department of CSE-Cyber Security, Geethanjali College of Engineering and Technology, is a record of original work carried out by us during the academic year 2026-2027, under the guidance of Dr. Chiranjeevi Phaneendra, Associate Professor, Department of CSE-Cyber Security. We further declare that this report has not been submitted to any other institution or university for the award of any degree."

Add-P -Text "" -SpaceAfter 300
Add-P -Text "Name of the Students:" -SizeHalfPt 24 -Bold $true -SpaceAfter 80
Add-P -Text "1. A. Shiva (25R11A62D1)" -SizeHalfPt 23 -SpaceAfter 40
Add-P -Text "2. Chinthamaduku Aditya (25R11A62E5)" -SizeHalfPt 23 -SpaceAfter 40
Add-P -Text "3. G. Sidhardha (25R11A62F7)" -SizeHalfPt 23 -SpaceAfter 300

Add-P -Text "Place: GCET, Hyderabad" -SizeHalfPt 22 -SpaceAfter 40
Add-P -Text "Date:  November 2026" -SizeHalfPt 22 -SpaceAfter 100

Add-PageBreak

# TABLE OF CONTENTS
Add-P -Text "TABLE OF CONTENTS" -SizeHalfPt 32 -Bold $true -Color "1B365D" -Align "center" -SpaceAfter 240

Add-Table -Headers @("Chapter / Section", "Title", "Page No.") -Rows @(
    @("1", "Abstract", "i"),
    @("2", "Introduction", "1"),
    @("2.1", "About the Project", "1"),
    @("2.2", "Project Outcomes and Objectives", "2"),
    @("3", "System Design", "3"),
    @("3.1", "System Architecture", "3"),
    @("3.2", "Modules", "5"),
    @("3.3", "Backend Design & 3NF Normalization", "6"),
    @("4", "Implementation", "8"),
    @("4.1", "Modules Implementation", "8"),
    @("4.2", "Sample Code", "10"),
    @("4.3", "Sample Output Screenshots / Results", "14"),
    @("5", "Conclusion & Future Enhancements", "16"),
    @("6", "References", "17"),
    @("Annexure A", "Program Outcomes (POs) & PSOs Mapping", "18"),
    @("Annexure B", "Sustainable Development Goals (SDGs) Mapping", "19"),
    @("Annexure C", "Team Summary & Abstract Card", "20")
) -Widths @(1600, 6360, 1400)

Add-PageBreak

# CHAPTER 1: ABSTRACT
Add-H1 "1. Abstract"

Add-Body "Managing domestic and international tour packages, customer profiles, room allocations, dynamic group discounts, and multi-gateway payment settlements involves complex, interconnected workflows. In traditional travel agencies, these tasks are routinely conducted using manual record registers or fragmented spreadsheets, creating frequent pricing calculation mistakes, reservation clashes, unsecured credential storage, and lengthy delays in customer confirmation."

Add-Body "Travel and Tourism Management System is a comprehensive, enterprise-style desktop application developed in Java 17+ and Java Swing with modern FlatLaf UI styling, backed by a relational MySQL 8.0+ database connected via JDBC with parameterized PreparedStatement queries. The database is strictly normalized to Third Normal Form (3NF) across six relational tables (users, destinations, hotels, packages, bookings, and payments), with user security strengthened through SHA-256 password hashing and cryptographically generated 16-byte random salts."

Add-Body "The project demonstrates practical implementation of core Object-Oriented Programming (OOP) paradigms: inheritance (Person to Customer, TravelPackage to Domestic/International, Payment to Upi/Card/NetBanking), polymorphism (uniform payment processing and specialized domestic tour discounts), abstraction (abstract base classes and Bookable/PriceCalculable/Payable interfaces), encapsulation (private variables with input validation guards), and proven design patterns (Singleton connection management, Data Access Object (DAO) architecture, Service Layer isolation, and domain-specific custom checked/unchecked exceptions)."

Add-P -Text "Keywords: Java 17, Java Swing, FlatLaf, JDBC, MySQL, 3NF Normalization, Object-Oriented Programming, DAO Pattern, Password Hashing, Travel & Tourism Management." -SizeHalfPt 22 -Bold $true -Italic $true -SpaceBefore 140 -SpaceAfter 200

Add-PageBreak

# CHAPTER 2: INTRODUCTION
Add-H1 "2. Introduction"

Add-Body "The travel and hospitality industry demands responsive, secure, and intuitive computing systems to manage traveler onboarding, tour exploration, package reservation, and instant payment settlement. Modern travel agencies must maintain accurate inventory of holiday destinations, partner hotels, and flight itineraries while ensuring transparent billing with group discounts, dynamic room surcharges, and Goods & Services Tax (GST)."

Add-Body "This report presents the Travel and Tourism Management System, designed and implemented as a Project-Based Learning (PBL) component for the course Object-Oriented Programming through Java. The application delivers an end-to-end desktop software solution uniting robust Object-Oriented design principles with sound relational database management practices."

Add-H2 "2.1 About the Project"

Add-P -Text "Problem Statement:" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 80 -SpaceAfter 60
Add-Body "• Manual Record Keeping: Booking details, passenger manifests, and hotel reservations recorded on paper registers or scattered Excel sheets lead to clerical errors and uncoordinated updates."
Add-Body "• Cyber Security & Privacy Risks: Conventional desktop applications often store user credentials in plain text or simple reversible encodings, exposing sensitive customer information to credential theft."
Add-Body "• Rigid and Inaccurate Billing: Failure to automate seasonal package discounts, tiered group deductions, and mandatory taxes causes billing disputes between agencies and travelers."
Add-Body "• Monolithic Architecture: Tightly coupling user interface code directly with SQL queries creates fragile codebases that are difficult to debug, extend, or maintain."

Add-P -Text "Proposed Solution:" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 140 -SpaceAfter 60
Add-Body "Travel and Tourism Management System resolves these challenges through a unified desktop platform:"
Add-Body "• Enterprise Three-Tier Layering: Clean separation of User Interface (Swing views), Business Logic (Services and Calculators), and Data Access (DAO pattern with Singleton JDBC connectivity)."
Add-Body "• Relational Integrity in 3NF: A normalized MySQL database enforcing foreign key cascades, unique constraints, and atomic field structures, eliminating data redundancy."
Add-Body "• Strong Password Cryptography: Passwords stored as SHA-256 digests combined with individual 16-byte random salts generated via SecureRandom, safeguarding against rainbow table and dictionary attacks."
Add-Body "• Polymorphic Multi-Channel Payment Simulator: Realistic payment processing for UPI (VPA format check), Credit/Debit Card (Luhn algorithm checksum verification), and Net Banking, resulting in printable, itemized digital receipts."

Add-P -Text "Technology Stack Table:" -SizeHalfPt 24 -Bold $true -SpaceBefore 140 -SpaceAfter 80
Add-Table -Headers @("Component", "Technology", "Version", "Role in Project") -Rows @(
    @("Programming Language", "Java", "17 LTS+", "Core application logic, OOP hierarchy, collections, multi-threading EDT"),
    @("User Interface", "Java Swing & FlatLaf", "3.4", "Modern desktop GUI: JFrame, CardLayout, JTable, modals, custom themes"),
    @("Database", "MySQL Server", "8.0+", "Relational persistence, normalized to 3NF, indexed query execution"),
    @("Connectivity Driver", "JDBC (mysql-connector-j)", "9.1.0", "Secure database connectivity via parameterized PreparedStatements"),
    @("Cryptography", "Java Security API", "Built-in", "SHA-256 message digests and 16-byte salt generation via SecureRandom"),
    @("Build Tool", "Apache Maven / Batch", "3.9+", "Dependency lifecycle management, classpath resolution, and build scripts"),
    @("Development IDE", "VS Code / IntelliJ", "Latest", "Source code authoring, version control, and interactive debugging")
) -Widths @(2000, 2200, 1160, 4000)

Add-H2 "2.2 Project Outcomes and Objectives"

Add-P -Text "Objectives:" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 80 -SpaceAfter 60
Add-Body "1. To design and implement a real-world enterprise desktop application adhering to core Object-Oriented Programming (OOP) principles in Java."
Add-Body "2. To structure the application using recognized design patterns: Singleton Pattern, Data Access Object (DAO) Pattern, and Service Layer architecture."
Add-Body "3. To engineer a Third Normal Form (3NF) relational database schema ensuring data consistency, entity integrity, and cascading foreign key constraints."
Add-Body "4. To build a modern, intuitive graphical user interface using Java Swing and FlatLaf with smooth CardLayout navigation."
Add-Body "5. To implement security measures including cryptographic salted password hashing and algorithmic payment validation (Luhn checksum)."

Add-P -Text "Outcomes:" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 140 -SpaceAfter 60
Add-Body "• Production-ready desktop application with eight coordinated modules covering customer onboarding, package discovery, booking, dynamic billing, and payment processing."
Add-Body "• Elimination of SQL injection vulnerabilities across all database operations through 100% parameterized PreparedStatements."
Add-Body "• Polymorphic payment processing engine supporting three realistic payment channels and instant printable receipts."
Add-Body "• Clean, maintainable codebase with clear separation of concerns, eliminating duplicate SQL code through reusable DAOs."
Add-Body "• Comprehensive alignment with NBA Program Outcomes (POs), Program Specific Outcomes (PSOs), and UN Sustainable Development Goals (SDGs)."

Add-PageBreak

# CHAPTER 3: SYSTEM DESIGN
Add-H1 "3. System Design"

Add-Body "This chapter presents the architectural framework, component hierarchy, functional modules, and relational database schema of the Travel and Tourism Management System."

Add-H2 "3.1 System Architecture"

Add-Body "The application is built on a Three-Tier Layered Architecture that guarantees high cohesion, loose coupling, and maintainability. The Presentation Layer interacts exclusively with the Business Logic Service Layer, which in turn coordinates with the Data Access Layer to interact with MySQL."

Add-Table -Headers @("Architectural Layer", "Components & Responsibilities") -Rows @(
    @("Presentation Layer (UI)", "LoginFrame, RegisterFrame, DashboardFrame, CardLayout panels (PersonalDetailsPanel, UpdateDetailsPanel, CheckPackagesPanel, BookPackagePanel, MyBookingsPanel, PaymentsPanel, AboutPanel), PackageDetailDialog, PaymentDialog, ReceiptDialog, UIHelper."),
    @("↕", "Event Dispatch Thread (EDT) actions pass validated user input to business services"),
    @("Business Logic Layer (Service & Model)", "AuthService, BookingService, PricingCalculator. Domain entities: Person, Customer, TravelPackage, DomesticPackage, InternationalPackage, Booking, Payment, UpiPayment, CardPayment, NetBankingPayment, Destination, Hotel. Custom Exceptions."),
    @("↕", "Services invoke DAO methods and execute domain rules (pricing formulas, salted hashing)"),
    @("Data Access Layer (DAO & DB)", "UserDAO, PackageDAO, BookingDAO, PaymentDAO, DBConnection (Singleton), DBConfig, Validator, PasswordUtil. Parameterized PreparedStatement queries."),
    @("↕", "JDBC Driver (mysql-connector-j 9.1.0) executes SQL queries over TCP/IP"),
    @("Data Layer (Relational Storage)", "MySQL 8.0+ Database 'travel_tourism' with 3NF-normalized tables: users, destinations, hotels, packages, bookings, payments.")
) -Widths @(2800, 6560)

Add-P -Text "Package Structure in com.travel.tourism:" -SizeHalfPt 24 -Bold $true -SpaceBefore 140 -SpaceAfter 80
Add-Table -Headers @("Sub-Package", "Primary Contents & Role") -Rows @(
    @("model", "Domain models: Person (abstract), Customer, TravelPackage (abstract), DomesticPackage, InternationalPackage, Booking, Payment (abstract), UpiPayment, CardPayment, NetBankingPayment, Destination, Hotel. Interfaces: Bookable, PriceCalculable, Payable."),
    @("dao", "Data Access Objects: UserDAO, PackageDAO, BookingDAO, PaymentDAO. Contains all SQL queries, mapping ResultSets to domain model objects."),
    @("service", "Business logic controllers: AuthService (session & authentication), BookingService (reservation lifecycle), PricingCalculator (group discounts & GST tax)."),
    @("ui", "Swing views: DashboardFrame with sidebar navigation & CardLayout, LoginFrame, RegisterFrame, modal dialogs (PackageDetailDialog, PaymentDialog, ReceiptDialog), and module panels."),
    @("util", "Centralized helpers: DBConnection (thread-safe Singleton), DBConfig (connection parameters), PasswordUtil (SHA-256 + salt), Validator (regex & Luhn check), UIHelper (FlatLaf styling)."),
    @("exception", "Custom exception hierarchy: InvalidLoginException, PaymentFailedException, InvalidInputException, DatabaseException.")
) -Widths @(2000, 7360)

Add-P -Text "Object-Oriented Concepts Applied:" -SizeHalfPt 24 -Bold $true -SpaceBefore 140 -SpaceAfter 80
Add-Table -Headers @("OOP Concept", "Application in Travel & Tourism Management System") -Rows @(
    @("Encapsulation", "All model attributes (e.g. in Customer, Booking, TravelPackage, Payment) are declared private. Access is mediated through validated getters and setters."),
    @("Inheritance", "• Person (abstract) -> Customer (adds address, city, country, member_since).`n• TravelPackage (abstract) -> DomesticPackage, InternationalPackage.`n• Payment (abstract) -> UpiPayment, CardPayment, NetBankingPayment."),
    @("Polymorphism", "• Dynamic Payment Processing: PaymentDialog invokes payment.processPayment() uniformly on UPI, Card, or NetBanking objects.`n• Dynamic Discounting: DomesticPackage overrides calculateDiscount() to provide an additional 2% domestic tourism incentive."),
    @("Abstraction", "• Abstract classes: Person, TravelPackage, Payment cannot be instantiated directly.`n• Interfaces: Bookable, PriceCalculable, Payable specify behavioral contracts independent of implementation."),
    @("Composition", "• DashboardFrame has-a sidebar navigation panel, top header bar, and CardLayout view area.`n• TravelPackage has-a Destination and has-a Hotel entity."),
    @("Design Patterns", "• Singleton Pattern: DBConnection ensures a single, reusable JDBC connection.`n• DAO Pattern: Complete separation of SQL operations from UI and business models.`n• Service Layer: Business formulas isolated in PricingCalculator and BookingService.")
) -Widths @(2200, 7160)

Add-H2 "3.2 Modules"

Add-Body "The application is partitioned into eight coordinated modules accessed via the Dashboard sidebar:"

Add-Table -Headers @("Module Name", "Primary Class", "Functional Description") -Rows @(
    @("1. Authentication & Onboarding", "LoginFrame, RegisterFrame, AuthService", "Handles customer sign-in and sign-up with SHA-256 + salt password hashing, duplicate email verification, and input regex validation."),
    @("2. Customer Profile", "PersonalDetailsPanel, UpdateDetailsPanel", "Displays customer demographic details and permits updating phone, address, city, country, and secure password modification."),
    @("3. Package Catalog & Discovery", "CheckPackagesPanel, PackageDetailDialog", "Displays 12 curated packages (8 International + 4 Domestic) with photo cards, filter by category/price, and day-wise itinerary view."),
    @("4. Tour Package Reservation", "BookPackagePanel, PricingCalculator", "Interactive reservation builder allowing travelers to select travel date, number of people, and hotel room requirements with live price breakdown."),
    @("5. Reservation Management", "MyBookingsPanel, BookingDAO", "Tabular display of customer reservations with live status indicators (CONFIRMED, PENDING_PAYMENT, CANCELLED) and cancellation handling."),
    @("6. Payment Gateway", "PaymentsPanel, PaymentDialog", "Multi-tab checkout simulator supporting UPI (VPA check), Credit/Debit Card (Luhn checksum), and Net Banking simulations."),
    @("7. Digital Receipt Generation", "ReceiptDialog", "Generates an itemized, printable digital invoice displaying booking ID, transaction ID, customer details, fare breakdown, and payment status."),
    @("8. Documentation & Help", "AboutPanel", "Displays software architecture summary, OOP concept mapping, developer credentials, and user support contacts.")
) -Widths @(2200, 2400, 4760)

Add-H2 "3.3 Backend Design & 3NF Normalization"

Add-Body "The persistence layer is implemented in MySQL 8.0+ under database schema 'travel_tourism'. The schema is fully normalized to Third Normal Form (3NF):"
Add-Body "• First Normal Form (1NF): All attributes contain atomic values; no repeating groups exist."
Add-Body "• Second Normal Form (2NF): Meets 1NF, and all non-key attributes are fully functionally dependent on the entire primary key, eliminating partial dependencies."
Add-Body "• Third Normal Form (3NF): Meets 2NF, and no transitive dependencies exist (e.g. hotel details are isolated in 'hotels', and destination metadata resides in 'destinations')."

Add-Table -Headers @("Table Name", "Primary Key", "Foreign Keys", "Key Attributes & Constraints") -Rows @(
    @("users", "id (INT AUTO_INC)", "None", "name, email (UNIQUE), password (SHA-256), salt (VARCHAR 32), phone, address, city, country, member_since (DATE)."),
    @("destinations", "id (INT AUTO_INC)", "None", "country, city, description (TEXT), image_file_name (VARCHAR 100). UNIQUE(country, city)."),
    @("hotels", "id (INT AUTO_INC)", "destination_id -> destinations(id)", "name, star_rating (CHECK 1-5), room_type. ON UPDATE CASCADE ON DELETE RESTRICT."),
    @("packages", "id (INT AUTO_INC)", "destination_id -> destinations(id), hotel_id -> hotels(id)", "name, days (CHECK >=1), nights, meal_plan, transport_type, price_per_person (DECIMAL), places_covered, itinerary, package_type (ENUM 'DOMESTIC', 'INTERNATIONAL')."),
    @("bookings", "id (INT AUTO_INC)", "user_id -> users(id), package_id -> packages(id)", "travelers (CHECK 1-10), travel_date (DATE), total_price (DECIMAL), status (ENUM 'CONFIRMED', 'PENDING_PAYMENT', 'CANCELLED'), booking_date (DATETIME)."),
    @("payments", "id (INT AUTO_INC)", "booking_id -> bookings(id)", "method (ENUM 'UPI', 'CARD', 'NET_BANKING'), amount (DECIMAL), transaction_id (VARCHAR UNIQUE), status (ENUM 'SUCCESS', 'FAILED', 'PENDING'), payment_date.")
) -Widths @(1600, 1600, 2500, 3660)

Add-P -Text "Database Security & Connectivity Highlights:" -SizeHalfPt 24 -Bold $true -SpaceBefore 140 -SpaceAfter 60
Add-Body "• Parameterized PreparedStatements: All database queries utilize ? parameter placeholders, preventing SQL Injection vulnerabilities."
Add-Body "• Cryptographic Salted Hashing: Passwords are protected using SHA-256 digests concatenated with individual 16-byte random salts generated by java.security.SecureRandom."
Add-Body "• Transaction Management: Multi-step booking and payment state updates are executed with auto-commit disabled, issuing explicit commit() and rollback() to protect database consistency."

Add-PageBreak

# CHAPTER 4: IMPLEMENTATION
Add-H1 "4. Implementation"

Add-Body "This chapter details the technical implementation of key modules, architectural workflows, representative Java source code listings, and sample user interface screens."

Add-H2 "4.1 Modules Implementation"

Add-Body "1. Main Window and CardLayout Navigation: DashboardFrame initializes the FlatLaf modern look and feel, constructs a persistent left sidebar with navigation buttons, and maintains a CardLayout container panel. When the user selects any module, the corresponding card is switched dynamically without reloading unnecessary components."

Add-Body "2. Dynamic Package Discovery: CheckPackagesPanel loads active travel packages via PackageDAO, rendering visual package cards displaying thumbnail photos, country, price per person, duration, and star rating. Clicking 'View Details' opens PackageDetailDialog showing day-wise itineraries and package inclusions."

Add-Body "3. Reservation Builder & Pricing Engine: BookPackagePanel integrates PricingCalculator. When travelers enter participant count and room preferences, the system dynamically calculates base fare, applies tiered group discounts (5% for 3-5 persons, 10% for 6+ persons, plus 2% extra for domestic packages), and computes 5% GST."

Add-Body "4. Polymorphic Payment Checkout: PaymentDialog simulates a realistic payment gateway. The customer selects UPI, Card, or Net Banking. Selecting Card enforces Luhn algorithm checksum validation on the 16-digit card number. Upon completion, a unique transaction ID is generated, the booking status transitions to CONFIRMED, and an itemized ReceiptDialog is presented."

Add-P -Text "Sample Pseudocode: Dynamic Reservation and Price Calculation" -SizeHalfPt 22 -Bold $true -SpaceBefore 120 -SpaceAfter 60
$pseudoPrice = @"
BEGIN CalculatePackagePrice(package, travelers, travelDate)
  IF travelers < 1 OR travelers > 10 THEN
     THROW InvalidInputException("Travelers must be between 1 and 10")
  END IF
  baseAmount = package.pricePerPerson * travelers
  discountPercentage = package.calculateDiscount(travelers) // Polymorphic call
  discountAmount = baseAmount * (discountPercentage / 100.0)
  discountedTotal = baseAmount - discountAmount
  gstTax = discountedTotal * 0.05
  finalPrice = discountedTotal + gstTax
  RETURN finalPrice
END
"@
Add-CodeBlock $pseudoPrice

Add-P -Text "Sample Pseudocode: Polymorphic Payment Processing" -SizeHalfPt 22 -Bold $true -SpaceBefore 140 -SpaceAfter 60
$pseudoPay = @"
BEGIN ProcessCustomerPayment(bookingId, paymentMethod, amount, paymentDetails)
  CREATE paymentInstance based on paymentMethod (UpiPayment / CardPayment / NetBankingPayment)
  TRY
     paymentInstance.validate() // Throws PaymentFailedException on Luhn or format error
     transactionId = paymentInstance.processPayment() // Polymorphic simulation
     OPEN database connection; SET autoCommit = FALSE
     TRY
        INSERT INTO payments (booking_id, method, amount, transaction_id, status)
        UPDATE bookings SET status = 'CONFIRMED' WHERE id = bookingId
        COMMIT transaction
        SHOW ReceiptDialog(bookingId, transactionId, amount)
     CATCH SQLException
        ROLLBACK transaction; THROW DatabaseException("Payment persistence failed")
     END TRY
  CATCH PaymentFailedException ex
     DISPLAY user error dialog(ex.getMessage())
  END TRY
END
"@
Add-CodeBlock $pseudoPay

Add-H2 "4.2 Sample Code"

Add-P -Text "1. Thread-Safe Singleton Database Connection (DBConnection.java)" -SizeHalfPt 22 -Bold $true -SpaceBefore 120 -SpaceAfter 60
$codeDB = @"
package com.travel.tourism.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private static volatile Connection connection;

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            synchronized (DBConnection.class) {
                if (connection == null || connection.isClosed()) {
                    try {
                        Class.forName("com.mysql.cj.jdbc.Driver");
                        connection = DriverManager.getConnection(
                            DBConfig.URL, DBConfig.USER, DBConfig.PASSWORD);
                    } catch (ClassNotFoundException e) {
                        throw new SQLException("MySQL JDBC Driver not found", e);
                    }
                }
            }
        }
        return connection;
    }
}
"@
Add-CodeBlock $codeDB

Add-P -Text "2. Abstraction, Interfaces & Inheritance (Person.java & Customer.java)" -SizeHalfPt 22 -Bold $true -SpaceBefore 140 -SpaceAfter 60
$codePerson = @"
package com.travel.tourism.model;

// Abstract base class demonstrating Abstraction and Encapsulation
public abstract class Person {
    private int id;
    private String name;
    private String email;
    private String phone;

    public Person(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public abstract String getRole(); // Abstract method contract

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}

// Subclass demonstrating Inheritance and domain specialization
public class Customer extends Person {
    private String address;
    private String city;
    private String country;

    public Customer(int id, String name, String email, String phone,
                    String address, String city, String country) {
        super(id, name, email, phone);
        this.address = address;
        this.city = city;
        this.country = country;
    }

    @Override
    public String getRole() { return "CUSTOMER"; }

    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getCountry() { return country; }
}
"@
Add-CodeBlock $codePerson

Add-P -Text "3. Polymorphic Payment Hierarchy with Luhn Validation (CardPayment.java)" -SizeHalfPt 22 -Bold $true -SpaceBefore 140 -SpaceAfter 60
$codePayment = @"
package com.travel.tourism.model;

import com.travel.tourism.exception.PaymentFailedException;
import com.travel.tourism.util.Validator;
import java.util.UUID;

public class CardPayment extends Payment {
    private String cardNumber;
    private String expiry;
    private String cvv;

    public CardPayment(int bookingId, double amount, String cardNumber,
                       String expiry, String cvv) {
        super(bookingId, amount, "CARD");
        this.cardNumber = cardNumber;
        this.expiry = expiry;
        this.cvv = cvv;
    }

    @Override
    public boolean validate() throws PaymentFailedException {
        // Algorithmic Luhn checksum validation for cyber security
        if (!Validator.isValidCardNumber(cardNumber)) {
            throw new PaymentFailedException("Invalid card number. Luhn checksum failed.");
        }
        if (!Validator.isValidCVV(cvv)) {
            throw new PaymentFailedException("Invalid CVV. Must be 3 or 4 digits.");
        }
        return true;
    }

    @Override
    public String processPayment() throws PaymentFailedException {
        validate();
        this.transactionId = "TXN-CARD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.status = "SUCCESS";
        return this.transactionId;
    }
}
"@
Add-CodeBlock $codePayment

Add-P -Text "4. Password Hashing with SHA-256 and Cryptographic Salt (PasswordUtil.java)" -SizeHalfPt 22 -Bold $true -SpaceBefore 140 -SpaceAfter 60
$codeSecurity = @"
package com.travel.tourism.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordUtil {
    private PasswordUtil() { }

    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(salt));
            byte[] hashedPassword = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashedPassword);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm unavailable", e);
        }
    }
}
"@
Add-CodeBlock $codeSecurity

Add-H2 "4.3 Sample Output Screenshots / Results"

Add-P -Text "Fig 4.3.1: Application Login & Customer Registration Screen" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 100 -SpaceAfter 40
Add-Body "The Login and Registration interface provides secure customer onboarding. The registration dialog validates email formats, enforces password length, and verifies phone numbers before generating a cryptographically secure 16-byte random salt and SHA-256 hash. The login screen checks credentials against MySQL without exposing passwords in memory."

Add-P -Text "Fig 4.3.2: Travel & Tourism Dashboard and Package Catalog" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 120 -SpaceAfter 40
Add-Body "The main application window utilizes FlatLaf styling and a persistent dark navy sidebar. The 'Check Packages' panel presents interactive visual cards for all 12 curated packages (e.g. Maldives Beach Paradise, Swiss Alps Discovery, Golden Triangle Rajasthan). Each card displays the destination photo, price per person in INR, duration (days and nights), hotel rating, and a 'View Details' button opening a day-wise itinerary modal."

Add-P -Text "Fig 4.3.3: Tour Reservation Builder & Dynamic Fare Breakdown" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 120 -SpaceAfter 40
Add-Body "The 'Book Package' panel allows travelers to select their desired tour, travel date, and number of passengers. The live fare breakdown computes the base price, applies automated tiered group discounts (5% to 10%), includes specialized domestic promotions, and calculates 5% GST tax, presenting a completely transparent summary before booking confirmation."

Add-P -Text "Fig 4.3.4: Polymorphic Payment Gateway & Itemized Receipt Dialog" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 120 -SpaceAfter 40
Add-Body "The checkout dialog features tabs for UPI, Card, and Net Banking. Card payments execute real-time Luhn algorithm checksum verification. Upon successful payment settlement, the booking status automatically transitions to 'CONFIRMED' in MySQL, and an itemized printable digital receipt is generated with transaction ID, traveler count, and total paid."

Add-PageBreak

# CHAPTER 5: CONCLUSION
Add-H1 "5. Conclusion & Future Enhancements"

Add-Body "The Travel and Tourism Management System successfully automates the operational, catalog, booking, and payment workflows of a modern travel agency within a unified desktop application. Developed in Java 17+ with Java Swing and FlatLaf, the application models real-world business requirements while maintaining high architectural standards."

Add-Body "Key engineering accomplishments achieved in this project include:"
Add-Body "• Practical Demonstration of OOP Principles: Rigorous application of Inheritance, Polymorphism, Abstraction, and Encapsulation across domain models and payment processors."
Add-Body "• Design Patterns Adoption: Systematic implementation of the Singleton Pattern for database connectivity, the DAO Pattern for clean SQL isolation, and the Service Layer for business rules."
Add-Body "• Relational Database Normalization: Comprehensive 3NF relational schema in MySQL 8.0+ ensuring entity integrity and foreign key cascading constraints."
Add-Body "• Application Cyber Security: Strong protection of user credentials via SHA-256 salted hashing and client-side Luhn card number checksum validation."

Add-P -Text "Future Enhancements:" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 140 -SpaceAfter 60
Add-Body "1. Live Flight & Hotel API Integration: Connecting to live GDS platforms (such as Amadeus or Sabre) for real-time flight availability and seat reservation."
Add-Body "2. Dynamic QR Code UPI Payments: Generating live dynamic UPI QR codes using payment gateway webhooks for instant mobile app scanning."
Add-Body "3. Administrative CMS Panel: Adding role-based access control (RBAC) allowing travel managers to add, update, and deactivate tour packages and seasonal rates."
Add-Body "4. Multi-Currency Support: Live foreign exchange (FX) currency converter for international travelers browsing foreign tour packages."
Add-Body "5. Cloud-Hosted Database Deployment: Migrating the local MySQL database to a cloud-managed provider (such as Aiven or AWS RDS) with SSL encryption."

Add-PageBreak

# CHAPTER 6: REFERENCES
Add-H1 "6. References"

Add-Body "[1] H. Schildt, Java: The Complete Reference, 12th ed., New York, NY: McGraw-Hill Education, 2021."
Add-Body "[2] Oracle Corporation, ""Creating a GUI With JFC/Swing,"" The Java Tutorials, [Online]. Available: https://docs.oracle.com/javase/tutorial/uiswing/"
Add-Body "[3] Oracle Corporation, ""JDBC Database Access,"" The Java Tutorials, [Online]. Available: https://docs.oracle.com/javase/tutorial/jdbc/basics/"
Add-Body "[4] B. Eckel, Thinking in Java, 4th ed., Upper Saddle River, NJ: Prentice Hall, 2006."
Add-Body "[5] E. Gamma, R. Helm, R. Johnson, and J. Vlissides, Design Patterns: Elements of Reusable Object-Oriented Software, Reading, MA: Addison-Wesley, 1994."
Add-Body "[6] MySQL AB, MySQL 8.0 Reference Manual: Relational Database Design, Normalization and Constraints, Oracle Corporation, [Online]. Available: https://dev.mysql.com/doc/refman/8.0/en/"
Add-Body "[7] FormDev Software, FlatLaf - Clean, modern Flat Look and Feel for Java Swing, [Online]. Available: https://www.formdev.com/flatlaf/"
Add-Body "[8] National Institute of Standards and Technology (NIST), FIPS PUB 180-4: Secure Hash Standard (SHS), U.S. Department of Commerce, 2015."

Add-PageBreak

# ANNEXURE A: PROGRAM OUTCOMES (POs) & PROGRAM SPECIFIC OUTCOMES (PSOs)
Add-H1 "Annexure A: Program Outcomes (POs) & PSOs Mapping"

Add-P -Text "PROGRAM OUTCOMES (POs)" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 80 -SpaceAfter 60
Add-Body "1. Engineering Knowledge: Apply knowledge of mathematics, natural science, computing, engineering fundamentals and an engineering specialization to develop solutions to complex engineering problems."
Add-Body "2. Problem Analysis: Identify, formulate, review research literature and analyze complex engineering problems reaching substantiated conclusions with consideration for sustainable development."
Add-Body "3. Design/Development of Solutions: Design creative solutions for complex engineering problems and design systems/components/processes to meet identified needs with consideration for public health, safety, cost, culture, society and environment."
Add-Body "4. Conduct Investigations of Complex Problems: Conduct investigations of complex problems using research-based knowledge including design of experiments, analysis & interpretation of data."
Add-Body "5. Engineering Tool Usage: Create, select and apply appropriate techniques, resources and modern engineering & IT tools (Java 17, Swing, MySQL, Maven) recognizing their limitations."
Add-Body "6. The Engineer and The World: Analyze and evaluate societal and environmental aspects while solving complex engineering problems for its impact on sustainability."
Add-Body "7. Ethics: Apply ethical principles and commit to professional ethics, human values, diversity, inclusion; adhere to national & international cyber laws."
Add-Body "8. Individual and Collaborative Team work: Function effectively as an individual, and as a member or leader in diverse/multi-disciplinary teams."
Add-Body "9. Communication: Communicate effectively and inclusively within the engineering community and society at large, write effective reports and design documentation."
Add-Body "10. Project Management and Finance: Apply knowledge and understanding of engineering management principles and economic decision-making to manage projects."
Add-Body "11. Life-Long Learning: Recognize the need for, and have the preparation and ability for independent and life-long learning in the broadest context of technological change."

Add-P -Text "PROGRAM SPECIFIC OUTCOMES (PSOs) - CSE-CYBER SECURITY" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 120 -SpaceAfter 60
Add-Body "PSO1: Demonstrate competency in Programming and problem solving skills and apply those skills in solving computing problems."
Add-Body "PSO2: Select appropriate programming languages, Data structures and algorithms in combination with modern technologies and apply them in developing innovative solutions."
Add-Body "PSO3: Apply cryptographic algorithms for ensuring cyber security as per cyber laws, demonstrate awareness of security related issues and employ state of the art technologies to protect digital assets."

Add-P -Text "Mapping of Travel and Tourism Management System with POs and PSOs (✓ = mapped):" -SizeHalfPt 22 -Bold $true -SpaceBefore 140 -SpaceAfter 80

Add-Table -Headers @("Title of Project", "PO1", "PO2", "PO3", "PO4", "PO5", "PO6", "PO7", "PO8", "PO9", "PO10", "PO11") -Rows @(
    @("Travel and Tourism Management System", "✓", "✓", "✓", "", "✓", "", "", "✓", "✓", "✓", "✓")
) -Widths @(3160, 560, 560, 560, 560, 560, 560, 560, 560, 560, 600, 600)

Add-P -Text "" -SpaceAfter 60

Add-Table -Headers @("Title of Project", "PSO1", "PSO2", "PSO3") -Rows @(
    @("Travel and Tourism Management System", "✓", "✓", "✓")
) -Widths @(4860, 1500, 1500, 1500)

Add-PageBreak

# ANNEXURE B: SUSTAINABLE DEVELOPMENT GOALS (SDGs)
Add-H1 "Annexure B: Sustainable Development Goals (SDGs) Mapping"

Add-Body "The United Nations Sustainable Development Goals (SDGs) define global priorities for social, environmental, and economic sustainability. The Travel and Tourism Management System aligns directly with multiple goals by promoting digital tourism commerce and sustainable consumption."

Add-P -Text "UN Sustainable Development Goals (SDGs):" -SizeHalfPt 22 -Bold $true -SpaceBefore 60 -SpaceAfter 40
Add-Body "1. No Poverty | 2. Zero Hunger | 3. Good Health and Well-being | 4. Quality Education | 5. Gender Equality | 6. Clean Water and Sanitation | 7. Affordable and Clean Energy | 8. Decent Work and Economic Growth | 9. Industry, Innovation and Infrastructure | 10. Reduced Inequalities | 11. Sustainable Cities and Communities | 12. Responsible Consumption and Production | 13. Climate Action | 14. Life Below Water | 15. Life on Land | 16. Peace, Justice and Strong Institutions | 17. Partnerships for the Goals"

Add-P -Text "Mapping of Project with SDGs (✓ = mapped):" -SizeHalfPt 22 -Bold $true -SpaceBefore 120 -SpaceAfter 80

Add-Table -Headers @("Project Title", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17") -Rows @(
    @("Travel & Tourism", "", "", "", "", "", "", "", "✓", "✓", "", "", "✓", "", "", "", "", "")
) -Widths @(2560, 400, 400, 400, 400, 400, 400, 400, 400, 400, 400, 400, 400, 400, 400, 400, 400, 400)

Add-Body "• SDG 8 (Decent Work and Economic Growth): Promotes local and national economic vitality by digitizing tourism operations, supporting local hospitality vendors, and automating transparent commerce."
Add-Body "• SDG 9 (Industry, Innovation and Infrastructure): Fosters technological innovation by implementing modern enterprise architecture, secure cryptographic protocols, and robust relational data management."
Add-Body "• SDG 12 (Responsible Consumption and Production): Replaces wasteful paper-based booking registers and printed receipts with digital reservations and electronic itemized invoices."

Add-PageBreak

# ANNEXURE C: TEAM SUMMARY & ABSTRACT CARD
Add-H1 "Annexure C: Team Summary & Abstract Card"

Add-P -Text "Geethanjali College of Engineering and Technology (Autonomous)" -SizeHalfPt 24 -Bold $true -Color "1B365D" -Align "center" -SpaceAfter 40
Add-P -Text "Accredited by NAAC with A+ Grade; B.Tech. CSE, EEE, ECE accredited by NBA" -SizeHalfPt 20 -Italic $true -Align "center" -SpaceAfter 40
Add-P -Text "Sy. No: 33 & 34, Cheeryal (V), Keesara (M), Medchal District, Telangana – 501301" -SizeHalfPt 20 -Align "center" -SpaceAfter 140

Add-Table -Headers @("Roll Number", "Student Name", "Branch & Section") -Rows @(
    @("25R11A62D1", "A. Shiva", "CSE-Cyber Security, II-I"),
    @("25R11A62E5", "Chinthamaduku Aditya", "CSE-Cyber Security, II-I"),
    @("25R11A62F7", "G. Sidhardha", "CSE-Cyber Security, II-I")
) -Widths @(2800, 3560, 3000)

Add-P -Text "Project Abstract Summary:" -SizeHalfPt 24 -Bold $true -Color "1B365D" -SpaceBefore 140 -SpaceAfter 60
Add-Body "Travel and Tourism Management System is a modular desktop application engineered in Java 17+ and Java Swing with FlatLaf modern UI styling, connected to a 3NF-normalized MySQL 8.0+ relational database via JDBC. The system features eight cohesive modules spanning customer authentication, package discovery across 12 domestic and international tours, dynamic reservation building with tiered group discounts and GST, and a polymorphic payment simulator (UPI, Card with Luhn validation, Net Banking) issuing itemized digital receipts. The application demonstrates mastery of core Object-Oriented principles (Encapsulation, Inheritance, Polymorphism, Abstraction) alongside enterprise design patterns (Singleton, DAO, Service Layer) and strong cyber security safeguards (SHA-256 + 16-byte random salt password hashing)."

Add-P -Text "" -SpaceAfter 60

Add-Table -Headers @("Title of the Project", "Mapping - POs and PSOs", "Mapping - SDGs") -Rows @(
    @("Travel and Tourism Management System", "PO1, PO2, PO3, PO5, PO8, PO9, PO10, PO11; PSO1, PSO2, PSO3", "SDG 8, SDG 9, SDG 12")
) -Widths @(3500, 3860, 2000)

# FINALIZE XML
[void]$sb.Append('</w:body></w:document>')
[System.IO.File]::WriteAllText((Join-Path $tempDir "word\document.xml"), $sb.ToString(), [System.Text.Encoding]::UTF8)

# PACKAGE INTO ZIP (.docx)
$targetPath = (Resolve-Path .).Path
$finalDocx = Join-Path $targetPath $OutputPath
if (Test-Path $finalDocx) { Remove-Item -Force $finalDocx }
[System.IO.Compression.ZipFile]::CreateFromDirectory($tempDir, $finalDocx)
Remove-Item -Recurse -Force $tempDir

Write-Output "Successfully generated: $finalDocx"
Write-Output "File size: $((Get-Item $finalDocx).Length) bytes"
