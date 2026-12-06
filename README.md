This application was created in CS 460: Software Engineering for Mobile Devices at Central Washington University 
under the guidance of Dr. Shangyue Zhu. It was developed in Android Studio (API Level 24) using Java for the backend 
logic and XML for UI design.

The application allows the user to track the mammals they have seen, similar to some birdwatching apps. It utilizes a 
local database to allow the user to track their sightings without an Internet connection, and syncs the user's data 
with a Firebase database when there is an Internet connection. The application's mammal data was provided by the Mammal 
Diversity Database, which may be found here: https://www.mammaldiversity.org/. Each mammal has a corresponding Wikipedia 
link if the user wants to learn more about it. This application also uses the Google Maps API for the sighting map, 
which takes manual or approximate coordinates (from the device's location service) to populate sighting markers on the map.

Features include:
   - Creating a new account that does not require an Internet connection once the account is created
   - Logging into an existing account from any device that can launch the application
   - Login persistence on the device after the first login
   - Viewing a comprehensive, expandable list of seen mammals organized by order, family, and genus
   - An image of each mammal if one is available on the corresponding Wikipedia page
   - A default image for when there is not an available image for the selected mammal
   - Searching for a mammal by literal text
   - Searching for a mammal by applying a filter for order, family, and genus
   - Searching for a mammal with a combination of literal text and a filter
   - Redirection to a mammal's Wikipedia page for more information about it
   - Quick Add/Remove for a seen mammal from the search page or the mammal's page (indicated by the +/- button)
   - Adding a sighting with manual latitudinal and longitudinal coordinates or the coordinates provided by the device's location service
   - Viewing previous sightings and the corresponding coordinates
   - Viewing all sightings on an interactive Google Maps widget, with each sighting corresponding to a red marker
   - Clicking a Google Maps marker to see what mammal was seen at that location
   - A profile page to view details about the developers, acknowledgements, manually resyncing data, and logging out
   - Dynamic theme change (Light and Dark mode) based on the device's preferences

The following screenshots were taken on a Samsung Galaxy S21 and demonstrate the application's features in 
Light and Dark modes.

MammalDex app icon on the device:

<img width="30%" height="2400" alt="Screenshot_20261206_111044_One UI Home" src="https://github.com/user-attachments/assets/9de974d3-f74b-4ff7-aba8-cb5fd2f28410" />

Login page:

<img width="30%" height="2400" alt="Screenshot_20261206_103406_MammalDex" src="https://github.com/user-attachments/assets/6a453692-8944-45d3-944b-edb950855d4a" />
<img width="30%" height="2400" alt="Screenshot_20261206_105507_MammalDex" src="https://github.com/user-attachments/assets/dcd7f10c-76c3-4005-bae3-e4c5f0128004" />

Creating an account with required fields and password strength:

<img width="30%" height="2400" alt="Screenshot_20261206_103420_MammalDex" src="https://github.com/user-attachments/assets/6e8266d9-3d4f-47a1-a18b-893fe3510ee9" />
<img width="30%" height="2400" alt="Screenshot_20261206_105511_MammalDex" src="https://github.com/user-attachments/assets/1af55cf0-3238-484e-8e72-376c4ec03b20" />
<img width="30%" height="2400" alt="Screenshot_20261206_103428_MammalDex" src="https://github.com/user-attachments/assets/73299c2a-c8b7-4800-9a82-425b57aa82e1" />
<img width="30%" height="2400" alt="Screenshot_20261206_103454_MammalDex" src="https://github.com/user-attachments/assets/b380461f-7073-47f8-b033-1c7713d7d4db" />
<img width="30%" height="2400" alt="Screenshot_20261206_103523_MammalDex" src="https://github.com/user-attachments/assets/0f3568d1-e598-4446-9bc3-48da86e9d0ce" />
<img width="30%" height="2400" alt="Screenshot_20261206_103542_MammalDex" src="https://github.com/user-attachments/assets/d0e13a83-a883-43a0-bdf9-625bbf79f76a" />
<img width="30%" height="2400" alt="Screenshot_20261206_103548_MammalDex" src="https://github.com/user-attachments/assets/594e3767-346b-4d22-925c-7392ec16ab34" />
<img width="30%" height="2400" alt="Screenshot_20261206_103555_MammalDex" src="https://github.com/user-attachments/assets/c5e5d87d-675f-4ebc-8a4f-10eff2ceb0d3" />
<img width="30%" height="2400" alt="Screenshot_20261206_103606_MammalDex" src="https://github.com/user-attachments/assets/08c90567-6f70-4f7b-a9f5-71648afadc8f" />

Homepage - Dex tracker with species categorized by order, family, and genus:

<img width="30%" height="2400" alt="Screenshot_20261206_103633_MammalDex" src="https://github.com/user-attachments/assets/103ea235-028e-4e28-8fa7-3bc791f0140b" />
<img width="30%" height="2400" alt="Screenshot_20261206_105518_MammalDex" src="https://github.com/user-attachments/assets/4967a00a-ffb1-4799-aad5-2f48acf5099f" />
<img width="30%" height="2400" alt="Screenshot_20261206_103808_MammalDex" src="https://github.com/user-attachments/assets/bf4d4ad6-8d79-4a54-a600-53efee002064" />

Adding a mammal (Olympic Marmot) by Quick Add on the Search page, and by Add Sighting on its specific page with precise coordinates:

<img width="30%" height="2400" alt="Screenshot_20261206_105603_MammalDex" src="https://github.com/user-attachments/assets/be17af2a-45c3-4e2d-8bc7-cf939f99e3f9" />
<img width="30%" height="2400" alt="Screenshot_20261206_104218_MammalDex" src="https://github.com/user-attachments/assets/208ed739-57db-4bd8-b2d3-43d566312205" />
<img width="30%" height="2400" alt="Screenshot_20261206_104240_MammalDex" src="https://github.com/user-attachments/assets/b4125014-25d4-4978-aec8-d128e6ed32c0" />
<img width="30%" height="2400" alt="Screenshot_20261206_103905_MammalDex" src="https://github.com/user-attachments/assets/be320607-ef35-4186-9af6-5edeca0207b0" />
<img width="30%" height="2400" alt="Screenshot_20261206_104021_MammalDex" src="https://github.com/user-attachments/assets/6f241fb4-48c7-4b75-a619-1f10cd2ee221" />
<img width="30%" height="2400" alt="Screenshot_20261206_104028_MammalDex" src="https://github.com/user-attachments/assets/78483846-20e8-4528-960f-8f7b03ff3c5e" />
<img width="30%" height="2400" alt="Screenshot_20261206_104127_MammalDex" src="https://github.com/user-attachments/assets/2c89cb31-f536-417b-98b2-5955ffe002e2" />

Sightings Map page with Olympic Marmot marked as seen, and the corresponding entry on the Dex page:

<img width="30%" height="2400" alt="Screenshot_20261206_104157_MammalDex" src="https://github.com/user-attachments/assets/795a388c-c88b-45be-9fca-d146ba0ca906" />
<img width="30%" height="2400" alt="Screenshot_20261206_104323_MammalDex" src="https://github.com/user-attachments/assets/0a0ba25a-a051-4e17-a4f9-1b1f3e5e334e" />

Sightings Map with more sightings and broader geographical coverage:

<img width="30%" height="2400" alt="Screenshot_20261206_105029_MammalDex" src="https://github.com/user-attachments/assets/61ac4764-51ff-4af7-b9e2-6b14e936e6e2" />
<img width="30%" height="2400" alt="Screenshot_20261206_105045_MammalDex" src="https://github.com/user-attachments/assets/b53238c6-01a8-4284-8f18-7eda96b4c060" />
<img width="30%" height="2400" alt="Screenshot_20261206_105054_MammalDex" src="https://github.com/user-attachments/assets/bf90ad9e-d178-43cd-a564-7dbb3e2fd084" />
<img width="30%" height="2400" alt="Screenshot_20261206_105133_MammalDex" src="https://github.com/user-attachments/assets/66e767ea-7285-428c-ae8f-83a0694eb022" />

Search filtering by order, family, and genus:

<img width="30%" height="2400" alt="Screenshot_20261206_105224_MammalDex" src="https://github.com/user-attachments/assets/91037859-bb27-4244-802d-421825bb330a" />
<img width="30%" height="2400" alt="Screenshot_20261206_105232_MammalDex" src="https://github.com/user-attachments/assets/498cf91d-c6c5-413d-a6bb-e54a4143f2eb" />
<img width="30%" height="2400" alt="Screenshot_20261206_105241_MammalDex" src="https://github.com/user-attachments/assets/57798f91-152d-478a-80de-2d9223be85ba" />
<img width="30%" height="2400" alt="Screenshot_20261206_105250_MammalDex" src="https://github.com/user-attachments/assets/1da2d076-7f34-49ed-920c-dc0e05b4b561" />
<img width="30%" height="2400" alt="Screenshot_20261206_105337_MammalDex" src="https://github.com/user-attachments/assets/9e12a208-4fbe-4db7-a045-bfa3e256ab91" />
<img width="30%" height="2400" alt="Screenshot_20261206_105342_MammalDex" src="https://github.com/user-attachments/assets/95e0a9b6-9fb5-4a7e-9d50-6b7ac1a5910f" />

No results found when searching:

<img width="30%" height="2400" alt="Screenshot_20261129_162949_MammalDex" src="https://github.com/user-attachments/assets/86ff711c-f93b-489f-a5c0-7ded3f6bc3f1" />
<img width="30%" height="2400" alt="Screenshot_20261206_105406_MammalDex" src="https://github.com/user-attachments/assets/89ea616b-fe5f-4a4a-a8ba-370f50013f7f" />

Profile page and subsequent pages:

<img width="30%" height="2400" alt="Screenshot_20261206_105613_MammalDex" src="https://github.com/user-attachments/assets/a69f32dd-6947-4d6c-91b2-b754d2d58d11" />
<img width="30%" height="2400" alt="Screenshot_20261206_105432_MammalDex" src="https://github.com/user-attachments/assets/5f196a69-6a55-4076-9875-e020050a4e25" />
<img width="30%" height="2400" alt="Screenshot_20261206_105443_MammalDex" src="https://github.com/user-attachments/assets/9ca7b026-211c-41a5-be4b-12cd6eb8c5b2" />
<img width="30%" height="2400" alt="Screenshot_20261206_105447_MammalDex" src="https://github.com/user-attachments/assets/61df5e85-7345-444f-a618-f138b2d21c68" />
<img width="30%" height="2400" alt="Screenshot_20261206_105458_MammalDex" src="https://github.com/user-attachments/assets/01e35291-8aa6-4ac5-af37-62884cb8e0c8" />




