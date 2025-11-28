# VulnRef

## Computer Vulnerabililty and Exploit Vault.
**What will it do?**
The application acts as a local vulnerability and exploit reference database/manager. It will have the capability to add, view, search, and organize vulnerabilities and exploit paths that have been found in my journey of completing CTFs. It will include the following data per each vuln/exploit that is found:
- Affected Service
- CVE ID (if provided)
- Severity
- Description (what it does / how it works)
- Example Command(s) (how to use)

**Who is it for?**
This application is aimed at both students and enthusiasts in cybersecurity who take part in Capture the Flag (CTF) competitions and lab environments (HTB and PicoCTF) that often require the memorization of many different commands. This is a quick and easy offline solution to store findings during practice and offering a quick search in the case of real-world legal training and practice scenarios. 

**Why is this of interest to me?**
I actively participate in CTFs and have been working through retired machines and labs, where I constantly encounter new vulnerbilities and exploits within services. This ends up with a lot of memorization of commands and tools which are sometimes very niche but will halt progress in certain black-box testing situations. Having a personal, searchable tool with information I find useful will be both fun to build and very useful as it avoids most of the jargon that comes with online pre-existing tools such as exploitdb.com or vulndb.com. It also connects to my goals with computer science and wanting to build a career within cybersecurity together into a fun, niche project.

## User Stories

- As a user, I want to be able to add a Vulnerability(X variable) (service, CVE, desc, examples, etc.) to my VulnDatabase (Y) so I can record my findings.
- As a user, I want to be able to view a list of all Vulnerabilities so I can quickly scan what I stored.
- As a user, I want to be able to search by a service or keyword (ftp, smb, etc.) so I can find relevent entries fast.
- As a user, I want to be able to add filters (date published, severity, etc.), tags (Windows, Linux, HTB, Pico, etc.), and favorites to my searches allowing for even more specific searches.
- As a user, I want to be able to edit and delete existing entries to keep notes accurate and relevent. 

- As a user, I want to be able to optionally save my collection of Vulnerability entries to a file.
- As a user, I want to be able to load my collection of Vulnerabilities entries from a file into memory (if I so choose).

## Instructions for End User

- You can view the panel that displays the Xs that have already been added to the Y by looking at the left colummn and selecting a vuln for more details.
- You can generate the first required action related to the user story "adding multiple Xs to a Y" by clicking "Edit" then "Add vuln", "Edit", or "Delete" which allows you to fill a prompt with information and after pressing "OK" it updates the UI.
- You can generate the second required action related to the user story "adding multiple Xs to a Y" by clicking "Search" or "Filter" then "By Service", or any of the other options which allows you to fill a prompt with information and after pressing "OK" it updates the UI.
- You can locate my visual component by starting the application and observing the splash screen which contains a png.
- You can save the state of my application by clicking "File" then "Save" which writes to the JSON file in ./data based on current database.
- You can reload the state of my application by clicking "File" then "Load" which reads from the JSON file in ./data and updates UI.

## Phase 4: Task 2

Sample event log with loading, adding, favoriting, removing, and saving.

Thu Nov 27 17:05:26 PST 2025
Added a new vulnerability with id: id

Thu Nov 27 17:05:26 PST 2025
Added a new vulnerability with id: something

Thu Nov 27 17:05:26 PST 2025
Added a new vulnerability with id: some

Thu Nov 27 17:05:26 PST 2025
Added a new vulnerability with id: a

Thu Nov 27 17:05:31 PST 2025
Added a new vulnerability with id: abc

Thu Nov 27 17:05:34 PST 2025
Set affected service to: Unsassigned
Thu Nov 27 17:05:34 PST 2025
Set CVE to:
Thu Nov 27 17:05:34 PST 2025
Set severity to: Unassigned
Thu Nov 27 17:05:34 PST 2025
Set description to:
Thu Nov 27 17:05:34 PST 2025
Marked vuln with id: abc as favorite
Thu Nov 27 17:05:38 PST 2025
Removed vulnerability with id: abc

Thu Nov 27 17:05:39 PST 2025
Updated to JSON save file

Thu Nov 27 17:05:42 PST 2025
Updated to JSON save file

## Phase 4: Task 3

There are 3 major refactors that I would make if I had more time to work on the project. 

The first refactor would be to change the primary VulnDatabase ArrayList that collects all Vulnerabilities into a HashSet. This combined with overriding the hashcode and .equals would allow for easier and more efficient validation when considering duplicate ids within the vulnerabilities that are added. This would not only make validation easier, but it would also be significantly less prone to errors.

The second refactor would be to abstract the MainGUI class into more classes each with its own functions and helpers to follow closer to the single responsibility principle. As of present the MainGUI class manages: input, validation, parsing, and mutating objects via setters which is really messy and a lot of work for a single class. I would try to add a controller class in which adding vulns, editing vulns, saving/loading the DB, and basic validation would occur. This would make the codebase easier to work with as long hard to read scripts would be avoided, and things would be easier to find and modify.

The third refactor that I would do would be to add some functions within Vulnerability which would condense the many setters that are called on add or edit into a more easy to use format. A single method with many inputs which modifies the state of an existing vuln would allow for: a single place to handle updating states, a more centralized logging system, making the codebase smaller, hence easier to maintain, and lastly condensing many code snippets from ui into single lines to prevent repetitive code. 
