# Wanderstand

## About the project
I got the idea for this project when I was looking for a birthday present for my friend. I remembered a stand with handmade jewelry that I saw before in the city, but I couldn't find its current location and working hours. Then I thought how useful it would be to have an application with all the information about these stands in one place.

Wanderstand is an application developed in the Clojure programming language. The main idea of ​​the project is to make it easier for visitors to find smaller stands that often change location and are generally not available on platforms like Google Maps. Information about the location, working hours and the offer of the stands is most often published by the vendors on their social networks, which is why visitors have to search through different profiles in order to find the necessary information.

On the other hand, vendors are enabled to publicize their stands, increase their visibility and attract a larger number of visitors, but also to more easily find bazaars in which they could participate. The app makes it easier for bazaar organizers to find interested vendors and manage their applications.

Visitors can also get stand recommendations based on their interests and previous ratings. If they want to visit more stands, the application can create a walk plan for them depending on how much time they have available.

## Main features

### Visitors
- View bazaars
- Search for stands by city and product category
- View information about stands
- Rate stands
- Add and remove favorite categories
- Get personalized stand recommendations
- Generate a personalized walk plan

### Vendors
- Post stands with location, product category and working hours
- View available bazaars
- Apply for participation in bazaars

### Organizers
- Create a bazaar
- View vendors' applications
- Accept and reject applications
- Close a bazaar

## Recommendation system
Recommending stands to visitors is done in the following way. For the visitor to whom we want to recommend stands, other visitors with similar tastes are sought. Their similarity is determined based on the average absolute difference between the ratings they gave to the same stands.

Then, stands that have been rated by other visitors, and which have not yet been rated by the selected visitor, are observed. For each of those stands, a predicted rating is calculated as a weighted average of the ratings of other visitors, with the degree of their similarity to the selected visitor being used as a weight. In the end, a maximum of five stands in his city with the highest predicted ratings are recommended, provided that their predicted ratings are at least 3.5.

If it is not possible to get recommendations this way, the system recommends the best-rated stands from the visitor's favorite categories. If the visitor has no favorite categories or there are no stands in his favorite categories that meet the recommendation requirements, the best-rated stands in his city are recommended, regardless of category. 

Also, with each recommendation, the reason why the stand was recommended is given.

Ready-made libraries for recommendation systems were not used to implement the algorithm.

## Personalized walk planner
In addition to stand recommendations, visitors have the option of getting a walk plan. Based on the entered time interval in which the visitor wants to visit the stands, previously received recommendations and the working hours of the stands, the system generates a walk plan.

30 minutes are allotted for a visit to one stand, and stands that are open during the entire duration of the visit and which are not yet included in the plan are observed for each time slot. If there are several such stands, the one that closes the earliest is chosen.

At the end, the visitor receives a list of stands with the estimated time of visit to each of them. The distance between stands and the time required to get from one stand to another are not taken into account.

## Recommendation system evaluation
To evaluate the algorithm's performance, its results were compared with those of an approach that uses the average rating of a stand as the predicted rating.

Each rating was removed one at a time, and then both approaches were used to predict the hidden rating based on the remaining ratings.

The Mean Absolute Error (MAE) metric was used to measure the difference between the predicted and actual ratings.

Based on the data in the database, the average error was approximately 1.1 when visitor similarity was taken into account, compared to approximately 1.7 when the average rating of a stand was used. It can therefore be concluded that the implemented algorithm yields better results on this dataset.

## Implementation and technologies
Wanderstand is an application written in the Clojure programming language. Data is stored in a MySQL database, which runs through XAMPP. The application is built as a REST API and has no frontend, so all features were tested using Postman.

In the application, the logic is separated from both the database and the API. User permissions are checked in the API, before any action is performed.

Libraries used:

- clojure 1.12.6: the core Clojure library
- next.jdbc 1.4.72: working with the database
- mysql-connector-j 26.10.0: driver for connecting to the MySQL database
- ring-jetty-adapter 1.15.6: running the application on a web server
- reitit 0.11.0: routing of requests
- muuntaja 0.6.12: reading and writing JSON
- midje 1.10.10: writing tests
- lein-midje 3.2.2: running tests with lein midje

## Testing
The application contains 123 tests written using the Midje library, which are run with the lein midje command.

There are three groups of tests:

logic tests: check the functions of the application without a database
database tests: check if the application successfully communicates with the MySQL database
API tests: check route responses and replace the database with mock objects using provided

The database tests change the data so it is necessary to re-import the SQL script before running the application.

## Instructions for starting the application
- XAMPP – start Apache and MySQL (check port, 3306 is set in the app) – run resources/wanderstand.sql if needed
- Backend – wanderstand project – lein run
- Application URL – http://localhost:3000

Copyright © 2026 FIXME

This program and the accompanying materials are made available under the
terms of the Eclipse Public License 2.0 which is available at
https://www.eclipse.org/legal/epl-2.0.

This Source Code may also be made available under the following Secondary
Licenses when the conditions for such availability set forth in the Eclipse
Public License, v. 2.0 are satisfied: GNU General Public License as published by
the Free Software Foundation, either version 2 of the License, or (at your
option) any later version, with the GNU Classpath Exception which is available
at https://www.gnu.org/software/classpath/license.html.
