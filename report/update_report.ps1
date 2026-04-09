 = 'Y:\Expense_Track\report\main.tex'
 = Get-Content -Raw -Path 

function Replace-Section(, , ) {
     = "\\section\{\}.*?(?=\\section\{|\\chapter\{|\\end\{normalsize\})"
    return [regex]::Replace(, , , [System.Text.RegularExpressions.RegexOptions]::Singleline)
}

 = @'
\section{Introduction}
{\setlength{\baselineskip}{1.0\baselineskip}
The rapid adoption of mobile apps for daily productivity has increased the need for simple and reliable personal finance tools. Many users still track expenses informally or not at all, which makes it difficult to understand spending patterns, manage lending, and control monthly budgets. Especially for students and young professionals, quick and accurate expense recording is essential for better money management.

To address this need, a mobile application named \textbf{Expense Tracker} is being designed and developed. The system provides a unified interface where users can add daily expenses, track lending and receiving with friends, and view summarized spending over different time periods. The application focuses on reducing friction in data entry while keeping the interface clean and easy to use.

The frontend is built using \textbf{Kotlin with Jetpack Compose}, enabling a modern, reactive, and responsive user interface. Core features include a dashboard for summaries, friend-wise balances, and quick entry dialogs. A \textbf{notification reading module} is implemented to detect payment-related notifications and show a popup reminder so users can add the transaction immediately. The system also provides \textbf{graph-based visual summaries} of expenses, which are currently functional and help users understand trends at a glance.

For persistent storage and real-time synchronization, the backend uses \textbf{Firebase Authentication} (anonymous sign-in) and \textbf{Cloud Firestore} as the database. This ensures that user data is stored securely and can be accessed reliably across sessions. The project is still under active development, but the current working features already provide a strong foundation that matches the intended end product.
\par
}
'@

 = @'
\section{Motivation}
{\setlength{\baselineskip}{1.0\baselineskip}
The motivation behind developing this application comes from the daily difficulty of tracking personal expenses and lending records accurately. Although many people want to manage their spending, they often forget to log transactions or rely on scattered notes, which leads to incomplete or inaccurate records. In lending scenarios, small amounts are frequently missed and disputes arise due to lack of clear tracking.

Another key motivation is to reduce the manual effort of logging payments. By reading payment notifications and showing a popup reminder, the system helps users record transactions immediately while details are fresh. This prevents missed entries and makes tracking more reliable. The inclusion of graph-based summaries further motivates users by giving clear visual feedback about spending patterns and lending status.

This project also serves as practical experience in building a full Android application with modern tools such as Jetpack Compose and Firebase. It provides exposure to real-time data handling, notification services, UI state management, and user-focused feature design.
\par
}
'@

 = @'
\section{Objectives}
{\setlength{\baselineskip}{0.95\baselineskip}
The primary objectives of this project were:
\begin{itemize}
    \setlength{\itemsep}{3pt}
    \item To design and develop a user-friendly mobile application for daily expense tracking.
    \item To allow users to record expenses, lending, and receiving with minimal effort.
    \item To provide friend-wise balance tracking and settlement summaries.
    \item To integrate notification reading and popup reminders for quick entry after payments.
    \item To display expense summaries in graphical form for better visualization of spending patterns.
    \item To implement secure and reliable data storage using Firebase Authentication and Firestore.
\end{itemize}
\par
}
'@

 = @'
\section{Scope}
{\setlength{\baselineskip}{1.0\baselineskip}
The scope of this project covers the complete development of a mobile expense tracking system, including requirement analysis, UI design, implementation, testing, and integration with cloud storage. The system focuses on providing a unified platform for recording expenses and managing lending with friends.

On the frontend, the scope includes a dashboard with recent transactions, friend-wise balance tracking, and visual summaries using graphs. The application supports manual entry of expenses and lending records, and also includes a notification-based popup reminder to capture transactions immediately after a payment event.

On the backend, the scope involves integrating Firebase Authentication for user identity and Cloud Firestore for persistent data storage. The system stores transactions, friend details, balances, and timestamps to ensure reliable tracking and summary generation.

Out of scope for the current version are features like voice-based entry, AI-driven repayment analysis, and automated WhatsApp reminders. These are considered for future enhancements.
\par
}
'@

 = Replace-Section  'Introduction' 
 = Replace-Section  'Motivation' 
 = Replace-Section  'Objectives' 
 = Replace-Section  'Scope' 

 = @'
\section{Background}
{\setlength{\baselineskip}{1.0\baselineskip}
With the growing use of mobile payment systems and UPI transactions, users make multiple small payments daily. However, most of these transactions are not recorded properly, leading to unclear spending habits and lack of budget awareness. This becomes more problematic when lending money to friends, as informal tracking often results in confusion about who owes what.

Most existing apps focus either on expense tracking or on simple note-based reminders, but they do not offer a smooth and integrated workflow that combines instant entry, lending management, and visual summaries. As a result, users either abandon tracking or rely on manual memory, which reduces accuracy and control over personal finance.
\par
}
'@

 = @'
\section{Identified Problems}
{\setlength{\baselineskip}{1.0\baselineskip}
During analysis of daily expense and lending workflows, the following key challenges were identified:

\begin{itemize}[leftmargin=1.5cm]
    \setlength{\itemsep}{4pt}
    \item \textbf{Irregular tracking:} Users often forget to log transactions, leading to incomplete records.
    \item \textbf{No instant entry flow:} Many apps require manual navigation and typing, which discourages quick logging.
    \item \textbf{Lending confusion:} Keeping track of who owes money and how much is often done informally, causing disputes.
    \item \textbf{Limited visualization:} Without graphs, users cannot easily understand spending patterns or monthly trends.
    \item \textbf{Fragmented tools:} People use separate apps or notes for expenses, reminders, and lending records.
    \item \textbf{Lack of proactive reminders:} Users are not alerted after payments, so important transactions are missed.
\end{itemize}
\par
}
'@

 = @'
\section{Summary}
{\setlength{\baselineskip}{1.0\baselineskip}
In summary, the core problem is the lack of a lightweight, unified system that allows users to record expenses immediately after a transaction, track lending with friends, and understand spending patterns visually. Existing solutions are either too manual, too fragmented, or lack proactive reminders.

There is a clear need for a mobile-first platform that combines quick entry, friend-wise lending management, and graph-based summaries in a single workflow. The Expense Tracker addresses this need by integrating notification-based reminders, structured data storage, and visual insights.
\par
}
'@

 = Replace-Section  'Background' 
 = Replace-Section  'Identified Problems' 
 = Replace-Section  'Summary' 

 = @'
\section{Objectives}
{\setlength{\baselineskip}{1.0\baselineskip}
The objectives of this project were defined based on the need to create a practical, fast, and reliable expense-tracking workflow for daily use. These objectives guided the design and development of the system.

\begin{itemize}[leftmargin=1.5cm]
    \setlength{\itemsep}{4pt}
    \item \textbf{To develop a mobile expense tracker} that is simple to use and quick to access.
    \item \textbf{To support expense, lend, and receive entries} so users can manage personal and friend-wise transactions.
    \item \textbf{To implement a notification reading and popup reminder flow} that enables instant logging after a payment occurs.
    \item \textbf{To provide graph-based summaries} for visual analysis of spending trends.
    \item \textbf{To ensure data persistence and synchronization} using Firebase Authentication and Cloud Firestore.
    \item \textbf{To design a clean and responsive UI} using Jetpack Compose and Material3 components.
\end{itemize}
\par
}
'@

 = @'
\section{Scope}
{\setlength{\baselineskip}{1.0\baselineskip}
The scope of this project includes development of a complete Android application for expense tracking, covering frontend UI, backend data storage, and notification-based quick entry.

\textbf{In Scope:}
\begin{itemize}[leftmargin=1.5cm]
    \setlength{\itemsep}{4pt}
    \item Dashboard with period-wise totals and recent transactions.
    \item Friend management with lending/receiving balances.
    \item Manual entry dialogs for expenses and lending records.
    \item Notification parsing with popup reminder for quick add.
    \item Graph-based expense summaries for better visualization.
    \item Firebase Auth and Firestore integration for persistent storage.
\end{itemize}

\textbf{Out of Scope (Current Version):}
\begin{itemize}[leftmargin=1.5cm]
    \setlength{\itemsep}{4pt}
    \item Voice-based entry during popup reminders.
    \item AI-based behavioral analysis of repayment patterns.
    \item Automated WhatsApp reminders for borrowers.
    \item Bank/UPI API auto-sync.
\end{itemize}
\par
}
'@

 = Replace-Section  'Objectives' 
 = Replace-Section  'Scope' 

 =  -replace '\\section\{Drawing System Features\}', '\\section{Core System Features}'
 =  -replace '\\section\{Problem Integration\}', '\\section{Notification Integration and Quick Add}'
 =  -replace '\\section\{Code Management System\}', '\\section{Friend Lending Module}'

 = @'
\section{Core System Features}
{\setlength{\baselineskip}{1.0\baselineskip}
The Expense Tracker provides essential features for consistent daily usage and quick expense logging.

\textbf{Key Features:}
\begin{itemize}[leftmargin=1.5cm]
    \setlength{\itemsep}{4pt}
    \item Expense, lend, and receive entry with purpose and timestamps.
    \item Dashboard totals for selected time periods (day, week, month, year).
    \item Friend-wise balance tracking with pending and recovery summaries.
    \item Recent transactions list for quick review.
    \item Graph-based expense summaries for visual analysis of trends.
\end{itemize}

These features ensure that users can both record transactions easily and understand their overall spending behavior.
\par
}
'@

 = @'
\section{Notification Integration and Quick Add}
{\setlength{\baselineskip}{1.0\baselineskip}
A key component of the Expense Tracker is its ability to capture transactions immediately after a payment occurs. The system uses a \textbf{Notification Listener Service} to detect payment-related messages (such as UPI, debited, paid, or transfer). Once a relevant notification is detected, a popup reminder is shown so the user can add the transaction instantly.

The popup opens the Quick Add screen with \textbf{pre-filled amount and payee details}, reducing manual effort and improving accuracy. This workflow ensures that transactions are logged at the right time, which significantly improves consistency in expense tracking.
\par
}
'@

 = @'
\section{Friend Lending Module}
{\setlength{\baselineskip}{1.0\baselineskip}
The Friend Lending module helps users track money lent to or received from friends in a structured way. Users can add friends with basic details and associate lending or receiving transactions with them. The system automatically calculates pending balances and recovery progress.

Key highlights include:
\begin{itemize}[leftmargin=1.5cm]
    \setlength{\itemsep}{4pt}
    \item Friend-wise balance summaries showing pending amounts.
    \item Detailed transaction history for each friend.
    \item Recovery progress indicator to visualize how much has been repaid.
    \item Mark Received option to quickly record repayments.
\end{itemize}

This module reduces confusion in informal lending and provides clarity on who owes what at any given time.
\par
}
'@

 = Replace-Section  'Core System Features' 
 = Replace-Section  'Notification Integration and Quick Add' 
 = Replace-Section  'Friend Lending Module' 

 = @'
\section{Database Design}
{\setlength{\baselineskip}{1.0\baselineskip}
The application uses \textbf{Firebase Cloud Firestore}, a NoSQL database, to store user data in a flexible and scalable format. Each user is authenticated (anonymously) and assigned a unique UID. All data is stored under that user’s document to ensure isolation and privacy.

\textbf{Main Stored Data:}
\begin{itemize}[leftmargin=1.5cm]
    \setlength{\itemsep}{4pt}
    \item \textbf{friends:} Stores friend details such as name, phone, and current credit balance.
    \item \textbf{transactions:} Stores expense, lend, and receive entries with amount, type, purpose, friend mapping, status, paid amount, and timestamp.
\end{itemize}

This schema supports quick retrieval of transactions, real-time updates across the UI, and accurate calculation of balances and summaries.
\par
}
'@

 = Replace-Section  'Database Design' 

 = @'
\section{Deployment}
{\setlength{\baselineskip}{1.0\baselineskip}
The Expense Tracker application is deployed in a development environment for testing and demonstration. The build system uses Gradle, and the application runs on Android devices and emulators.

\textbf{Deployment Steps:}
\begin{itemize}[leftmargin=1.5cm]
    \setlength{\itemsep}{4pt}
    \item Configure Firebase services and include \texttt{google-services.json}.
    \item Run the app using Android Studio with Gradle build tasks.
    \item Test real-time data sync with Firestore.
    \item Validate notification listener and quick add popup flow.
    \item Verify graph rendering and UI responsiveness on multiple devices.
\end{itemize}

Future deployment can include releasing the app on the Play Store with production-grade authentication and security rules.
\par
}
'@

 = Replace-Section  'Deployment' 

 = @'
\section{Frontend Technologies}

\subsection{Kotlin + Jetpack Compose}
{\setlength{\baselineskip}{0.95\baselineskip}
Kotlin was used as the primary programming language, and Jetpack Compose was used for building the UI. Compose’s declarative approach enabled clean and modular screen design, including the dashboard, friends list, and quick add screens. UI state is managed reactively, which makes updates smooth and consistent when data changes.
\par
}

\subsection{Material3 Components}
{\setlength{\baselineskip}{0.95\baselineskip}
Material3 was used to provide consistent and modern UI styling. Components such as cards, dialogs, chips, buttons, and navigation bars were implemented using Material3, ensuring a clean, familiar, and responsive interface across the entire application.
\par
}

\subsection{Navigation Compose}
{\setlength{\baselineskip}{0.95\baselineskip}
Navigation Compose was used to manage navigation between the main screens such as Dashboard, Friends, Friend Details, and Settings. It provides a structured routing system and enables smooth transitions while keeping UI logic modular and maintainable.
\par
}

\section{Backend / Cloud Technologies}

\subsection{Firebase Authentication}
{\setlength{\baselineskip}{0.95\baselineskip}
Firebase Authentication (anonymous sign-in) was used to create a unique identity for each user without requiring manual registration. This ensures secure separation of user data while keeping onboarding friction extremely low.
\par
}

\subsection{Cloud Firestore}
{\setlength{\baselineskip}{0.95\baselineskip}
Cloud Firestore was used as the primary database for the application. It stores friends and transactions in a structured but flexible NoSQL format. Firestore’s real-time listeners allow the UI to update instantly whenever data changes, which is essential for accurate balances and live summaries.
\par
}

\section{System / OS Features}

\subsection{Notification Listener Service}
{\setlength{\baselineskip}{0.95\baselineskip}
The Notification Listener Service was used to detect payment-related notifications such as UPI debits, transfers, or successful payments. This enables the app to trigger the quick add popup with pre-filled details, making transaction logging fast and accurate.
\par
}

\section{Development Tools}

\subsection{Android Studio \& Gradle}
{\setlength{\baselineskip}{0.95\baselineskip}
Android Studio was used as the primary IDE for development, debugging, and testing. Gradle (Kotlin DSL) handled dependency management, build configuration, and app compilation. Together, they provided a stable environment for rapid iteration.
\par
}
'@

 = [regex]::Replace(, '\\section\{Frontend Technologies\}.*?\\begin\{table\}',  + "
\\begin{table}", [System.Text.RegularExpressions.RegexOptions]::Singleline)

 = [regex]::Replace(, '\\begin\{tabular\}.*?\\end\{tabular\}', @'
\begin{tabular}{|l|l|p{5.5cm}|}
\hline
\textbf{Technology} & \textbf{Category} & \textbf{Purpose} \\
\hline
Kotlin & Frontend & Core language for Android development \\
\hline
Jetpack Compose & Frontend & Declarative UI framework \\
\hline
Material3 & Frontend & UI components and styling \\
\hline
Navigation Compose & Frontend & Screen navigation and routing \\
\hline
Firebase Authentication & Backend/Cloud & Anonymous user identity \\
\hline
Cloud Firestore & Database & Real-time data storage \\
\hline
Notification Listener & System & Payment detection and quick add \\
\hline
Android Studio & Development Tool & IDE and debugging \\
\hline
Gradle (Kotlin DSL) & Build Tool & Build and dependency management \\
\hline
\end{tabular}
'@, [System.Text.RegularExpressions.RegexOptions]::Singleline)

 = [regex]::Replace(, '\\caption\{.*?\}', '\\caption{Technology Stack for the Expense Tracker Application}', [System.Text.RegularExpressions.RegexOptions]::Singleline)

 = @'
\chapter{\centering{Achievements}}
\begin{normalsize}
\noindent

{\setlength{\baselineskip}{1.0\baselineskip}
The following achievements were accomplished during the development of this project:

\begin{itemize}[leftmargin=1.5cm]
    \setlength{\itemsep}{5pt}
    \item \textbf{Complete Mobile Application Development:} Successfully built a fully functional expense tracking application with modern Android components.
    \item \textbf{Notification-Based Quick Entry:} Implemented a working notification listener with popup reminders and pre-filled Quick Add flow.
    \item \textbf{Graph-Based Summaries:} Developed graph visualizations to analyze expense trends clearly.
    \item \textbf{Friend Lending Management:} Added friend-wise balance tracking with recovery progress and settlement updates.
    \item \textbf{Cloud Data Persistence:} Integrated Firebase Authentication and Firestore for secure, real-time storage.
    \item \textbf{Responsive UI:} Designed a clean and responsive interface using Jetpack Compose and Material3.
\end{itemize}
\par
}

\end{normalsize}
'@

 = [regex]::Replace(, '\\chapter\{\\centering\{Achievements\}\}.*?\\chapter\{\\centering\{Outcome / Results of Internship Work\}\}',  + "
\\chapter{\\centering{Outcome / Results of Internship Work}}", [System.Text.RegularExpressions.RegexOptions]::Singleline)

 = @'
\chapter{\centering{Outcome / Results of Internship Work}}
\begin{normalsize}
\noindent

{\setlength{\baselineskip}{1.0\baselineskip}
The project resulted in the successful development of an Android application named \textbf{Expense Tracker} that integrates expense logging, friend lending management, notification-based quick entry, and graph-based summaries into a single workflow.

The application currently allows users to record expenses, lends, and receives, view period-wise totals, track pending balances for friends, and add transactions instantly using popup reminders triggered from payment notifications. Data is stored reliably using Firebase Authentication and Cloud Firestore, ensuring persistence across sessions.

Overall, the system delivers a clean and efficient experience for daily expense management, with working features that closely match the intended final product. The following screenshots demonstrate the main interfaces of the application.
\par
}
'@

 = [regex]::Replace(, '\\chapter\{\\centering\{Outcome / Results of Internship Work\}\}.*?\\noindent\\textbf\{Screenshot 1: Main Drawing Canvas Interface\}',  + "
\\noindent\\textbf{Screenshot 1: Dashboard Overview}", [System.Text.RegularExpressions.RegexOptions]::Singleline)

 =  -replace 'Screenshot 1: Main Drawing Canvas Interface', 'Screenshot 1: Dashboard Overview'
 =  -replace 'Drawing Canvas Interface', 'Dashboard Overview'
 =  -replace 'Screenshot 2: Problem Integration Panel', 'Screenshot 2: Friends List'
 =  -replace 'Problem Integration Panel', 'Friends List'
 =  -replace 'Screenshot 3: Code Input Modal', 'Screenshot 3: Quick Add Entry'
 =  -replace 'Code Input Modal', 'Quick Add Entry'
 =  -replace 'Screenshot 4: MongoDB Database', 'Screenshot 4: Expense Graph Summary'
 =  -replace 'MongoDB Database', 'Expense Graph Summary'

 = @'
\chapter{\centering{Conclusion and Future Scope}}

\section{Conclusion}
{\setlength{\baselineskip}{1.0\baselineskip}
The Expense Tracker application provides a practical solution to the everyday problem of recording expenses and managing lending between friends. By combining manual entry, friend-wise balance tracking, notification-based quick entry, and graph-based summaries, the system helps users maintain accurate and organized financial records with minimal effort. The use of Jetpack Compose and Firebase ensures that the app is modern, responsive, and reliable.
\par
}

\section{Future Scope}
{\setlength{\baselineskip}{1.0\baselineskip}
Future enhancements can make the platform even more powerful and intelligent.

\begin{itemize}[leftmargin=1cm]
    \setlength{\itemsep}{4pt}
    \item \textbf{Voice-Based Entry:} Enable voice input during popup reminders so transactions can be logged without manual typing.
    \item \textbf{AI-Based Repayment Insights:} Analyze repayment behavior to indicate whether a person regularly repays on time and suggest risk status.
    \item \textbf{WhatsApp Reminder Integration:} Automatically send reminder messages to lenders or borrowers to reduce pending dues.
    \item \textbf{Advanced Analytics:} Add more detailed charts and category-wise breakdowns for deeper spending insights.
    \item \textbf{Smart Suggestions:} Recommend saving strategies or alerts based on spending trends.
\end{itemize}

These enhancements will transform the platform into a more comprehensive and scalable solution for personal finance management.
\par
}
'@

 = [regex]::Replace(, '\\chapter\{\\centering\{Conclusion and Future Scope\}\}.*?\\newpage',  + "
\\newpage", [System.Text.RegularExpressions.RegexOptions]::Singleline)

 = @'
\begin {thebibliography}{9}

\bibitem{firebaseauth}
Firebase. `Firebase Authentication.''
Used for anonymous user identity and secure access control.
\textit{Link:} https://firebase.google.com/products/auth

\bibitem{firestore}
Firebase. `Cloud Firestore.''
NoSQL database used to store transactions and friend data.
\textit{Link:} https://firebase.google.com/products/firestore

\bibitem{compose}
Android Developers. `Jetpack Compose.''
UI toolkit used for building the app interface.
\textit{Link:} https://developer.android.com/jetpack/compose

\bibitem{notificationlistener}
Android Developers. `Notification Listener Service.''
Used for detecting payment notifications and triggering quick add.
\textit{Link:} https://developer.android.com/reference/android/service/notification/NotificationListenerService

\end{thebibliography}
'@

 = [regex]::Replace(, '\\begin \{thebibliography\}\{9\}.*?\\end\{thebibliography\}', , [System.Text.RegularExpressions.RegexOptions]::Singleline)

Set-Content -Path  -Value 
Write-Output 'Updated main.tex'
