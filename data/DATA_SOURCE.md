# Dataset Source and Documentation

## 1. Dataset Overview

The recycling FAQ dataset was prepared for the RecycleAssist chatbot project.

It provides question-and-answer pairs that help the chatbot respond to common questions about waste classification, recycling practices, and recycling facilities.

The dataset currently contains 46 question-and-answer entries.

## 2. Supported Waste Categories

The dataset covers six waste categories:

1. Plastic
2. Paper
3. Cardboard
4. Glass
5. Metal
6. Organic waste

It also includes general topics related to waste preparation, contamination, recycling facilities, GPS, geolocation, and the project's application features.

## 3. Data Source

The dataset was manually prepared using general recycling knowledge and the defined scope of the project.

The questions and answers were written to provide basic guidance about waste classification and recycling practices.

The dataset is not an official database of recycling regulations or facility acceptance policies.

## 4. Dataset Structure

The CSV file contains three columns:

| Column | Description |
|---|---|
| index | Unique entry number |
| question | Question submitted by a chatbot user |
| answer | Reference answer used by the chatbot |

File location: `data/recycling_faq.csv`

## 5. Dataset Scope

The dataset is intended to support questions about:

- Waste classification
- Six supported waste categories
- Recycling preparation and sorting
- Contamination and material handling
- Recycling facilities
- GPS and geolocation
- RecycleAssist application features

## 6. Dataset Limitations

- The dataset covers only general recycling information.
- Recycling rules may differ between local authorities and facilities.
- Not every facility accepts all six waste categories.
- Facility operating hours and accepted materials may change.
- The dataset does not replace official recycling instructions.
- Answers may not cover every possible recycling question.

Users should confirm specific recycling requirements with the relevant facility or local authority.

## 7. Future Improvements

Future improvements may include:

- Adding more recycling questions and answers.
- Including verified local recycling guidelines.
- Adding reliable facility information.
- Reviewing answers based on chatbot testing.
- Updating the dataset when recycling requirements change.
