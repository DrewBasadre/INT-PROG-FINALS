const fs = require("fs");
const path = require("path");

const outputDir = path.join(__dirname, "..", "import-samples", "full-grade-subject-pack");

const gradeLevels = [
  "Kindergarten",
  "Grade 1",
  "Grade 2",
  "Grade 3",
  "Grade 4",
  "Grade 5",
  "Grade 6",
  "Grade 7",
  "Grade 8",
  "Grade 9",
  "Grade 10",
  "Grade 11",
  "Grade 12",
];

const subjects = {
  MATHEMATICS: [
    ["Counting and Shapes", "count objects from 1 to 20 and name basic shapes", "number", "a symbol that tells how many objects there are", "counting five pencils before writing the number 5", "a triangle can have four sides", ["count each object once", "match the count to a numeral", "name the shape you see"], "students can count, compare, and name circles, squares, triangles, and rectangles"],
    ["Addition and Subtraction Stories", "solve simple joining and taking-away problems", "sum", "the answer when two groups are added", "3 mangoes plus 2 mangoes makes 5 mangoes", "subtraction always makes a number bigger", ["read the story", "choose add or subtract", "write the number sentence"], "students can model and solve one-step number stories"],
    ["Place Value to 1,000", "read, write, and compare three-digit numbers", "place value", "the value of a digit based on its position", "406 has 4 hundreds, 0 tens, and 6 ones", "the digit 5 always means five ones", ["split the number into hundreds, tens, and ones", "compare the largest place first", "write the expanded form"], "students can explain what each digit means"],
    ["Multiplication and Division Facts", "use equal groups to multiply and divide", "factor", "a number multiplied by another number", "4 groups of 3 stars equals 12 stars", "division cannot be shown with equal groups", ["make equal groups", "count the total or group size", "write the multiplication or division sentence"], "students can connect multiplication and division"],
    ["Fractions as Parts of a Whole", "identify, compare, and model simple fractions", "denominator", "the bottom number that tells how many equal parts make the whole", "3/4 means three of four equal parts", "fractions can use unequal parts", ["check that parts are equal", "count selected parts", "write numerator over denominator"], "students can compare fractions with common denominators"],
    ["Decimals and Money", "read, compare, and add decimals to hundredths", "decimal point", "a mark separating whole numbers from parts of a whole", "P12.75 means twelve pesos and seventy-five centavos", "0.6 is always smaller than 0.45 because 6 is smaller than 45", ["line up decimal points", "compare tenths then hundredths", "add or subtract by place value"], "students can solve simple money and measurement problems"],
    ["Ratios and Percent", "describe relationships using ratios, rates, and percents", "ratio", "a comparison of two quantities", "2 red beads for every 3 blue beads", "50 percent means 50 out of 50", ["identify the two quantities", "write the comparison in order", "convert to percent when needed"], "students can use ratios in real-life comparisons"],
    ["Integers and Number Lines", "add, subtract, and compare positive and negative numbers", "integer", "a whole number, its opposite, or zero", "-3 is three units left of zero", "a negative number is always larger than zero", ["locate zero", "move right for positive values", "move left for negative values"], "students can model integer operations on a number line"],
    ["Linear Equations", "solve one-variable equations using inverse operations", "variable", "a letter that represents an unknown number", "x + 7 = 15 has the solution x = 8", "whatever is done to one side does not affect the other side", ["isolate the variable", "use inverse operations", "check the solution"], "students can solve and verify simple equations"],
    ["Functions and Patterns", "represent input-output relationships using tables and rules", "function", "a rule that gives exactly one output for each input", "the rule y = 2x gives 6 when x is 3", "one input can have many answers in a function", ["identify the input", "apply the rule", "record the output"], "students can compare patterns, tables, and equations"],
    ["Geometry and Right Triangles", "use angle, triangle, and measurement relationships", "hypotenuse", "the longest side of a right triangle", "a ladder leaning on a wall can form a right triangle", "the hypotenuse is always the shortest side", ["identify the right angle", "label the sides", "choose the correct relationship"], "students can reason about right triangle measurements"],
    ["Statistics and Probability", "summarize data and describe simple chance events", "mean", "the average found by adding values and dividing by how many values there are", "test scores of 80, 85, and 90 have a mean of 85", "probability can only be described as impossible", ["collect data", "organize it in a table or graph", "calculate or interpret the measure"], "students can make evidence-based conclusions from data"],
    ["Pre-Calculus Readiness", "analyze functions, graphs, and rates of change", "rate of change", "how much one quantity changes compared with another", "a line rising 3 units for every 1 unit right has rate of change 3", "a graph cannot show a relationship between quantities", ["read the axes", "compare changes in y and x", "describe the pattern"], "students can connect graphs, equations, and real situations"],
  ],
  SCIENCE: [
    ["My Senses and the Weather", "observe the world using senses and simple weather words", "observation", "information gathered by using the senses", "noticing that the sky is cloudy and the air feels cool", "scientists only guess and do not observe", ["look carefully", "describe what you notice", "record the weather word"], "students can describe sunny, rainy, cloudy, and windy days"],
    ["Living and Nonliving Things", "sort objects by needs, growth, and movement", "living thing", "something that grows, needs food or water, and can reproduce", "a plant growing new leaves", "rocks are living because they do not move", ["observe the object", "ask if it grows or needs food", "sort it into the correct group"], "students can explain why plants and animals are living things"],
    ["Plant Life Cycles", "describe how plants grow and change", "germination", "the start of growth when a seed sprouts", "a bean seed growing a small root", "plants do not need sunlight", ["plant the seed", "water and observe it", "record each growth stage"], "students can identify seed, sprout, seedling, and adult plant stages"],
    ["States of Matter", "classify solids, liquids, and gases", "matter", "anything that has mass and takes up space", "water changing into ice when cooled", "air is not matter because it is invisible", ["observe shape", "observe if it flows", "classify the state"], "students can describe properties of solid, liquid, and gas"],
    ["Rocks, Soil, and Earth Materials", "identify Earth materials and their uses", "mineral", "a natural solid material found in Earth", "using sand and gravel to help build roads", "all rocks are exactly the same", ["look at color and texture", "compare samples", "describe a possible use"], "students can explain how rocks and soil support daily life"],
    ["Human Body Systems", "describe how body organs work together", "organ", "a body part with a special job", "the heart pumping blood around the body", "the lungs pump blood", ["name the organ", "state its job", "connect it to a body system"], "students can match major organs to their functions"],
    ["Ecosystems and Food Chains", "explain how organisms depend on one another", "producer", "a living thing that makes its own food", "grass feeding a rabbit in a food chain", "consumers make their own food from sunlight", ["identify producers", "identify consumers", "show energy flow with arrows"], "students can build and explain simple food chains"],
    ["Cells and Microscopes", "identify cells as basic units of life", "cell", "the smallest unit of a living thing", "viewing onion skin cells under a microscope", "all cells are large enough to see without tools", ["prepare a slide", "use the microscope carefully", "draw what you observe"], "students can compare basic plant and animal cell parts"],
    ["Force and Motion", "describe how pushes and pulls change motion", "force", "a push or pull on an object", "kicking a ball to make it move", "an object changes speed without any force", ["identify the force", "observe direction", "describe the change in motion"], "students can connect force, speed, and direction"],
    ["Earth Systems and Natural Hazards", "describe interactions among land, water, air, and life", "erosion", "movement of soil or rock by water, wind, or ice", "rainwater carrying soil down a slope", "weathering and erosion are the same event", ["identify the Earth material", "identify the moving agent", "explain the change"], "students can explain causes and effects of Earth changes"],
    ["Atoms, Elements, and Compounds", "describe matter using particles and chemical symbols", "element", "a pure substance made of one kind of atom", "oxygen represented by the symbol O", "a compound contains only one kind of atom", ["identify the particles", "read the symbol or formula", "classify element or compound"], "students can distinguish elements from compounds"],
    ["Genetics and Heredity", "explain how traits are passed from parents to offspring", "gene", "a unit of heredity that influences a trait", "eye color being inherited from parents", "all traits come only from the environment", ["identify the trait", "connect it to inherited information", "predict possible outcomes"], "students can describe inherited and acquired traits"],
    ["Electricity and Circuits", "explain current, circuits, and electrical safety", "circuit", "a complete path where electric current can flow", "a bulb lighting when connected to a battery with wires", "electricity flows through an open circuit", ["connect the source", "complete the path", "test the device"], "students can identify open and closed circuits"],
  ],
  FILIPINO: [
    ["Alpabeto at Tunog", "kilalanin ang titik, tunog, at simpleng salita", "patinig", "titik na may bukas na tunog", "ang titik A sa salitang aso", "ang alpabeto ay walang patinig", ["pakinggan ang tunog", "hanapin ang titik", "bumuo ng salita"], "nakababasa ang mag-aaral ng payak na salita"],
    ["Pantig at Salita", "hatiin ang salita sa pantig at bumuo ng pangungusap", "pantig", "bahagi ng salita na binibigkas nang isang bagsak", "ba-ta sa salitang bata", "lahat ng salita ay may isang pantig lamang", ["bigkasin ang salita", "palakpakan ang bawat pantig", "isulat ang paghahati"], "nakapaghahati ang mag-aaral ng salita sa pantig"],
    ["Uri ng Pangungusap", "makilala ang pangungusap na pasalaysay, patanong, pautos, at padamdam", "patanong", "pangungusap na nagtatanong", "Saan ka pupunta?", "ang patanong ay laging nagtatapos sa tuldok", ["basahin ang pangungusap", "hanapin ang bantas", "tukuyin ang layunin"], "nakagagamit ang mag-aaral ng angkop na bantas"],
    ["Elemento ng Maikling Kuwento", "tukuyin ang tauhan, tagpuan, suliranin, at wakas", "tagpuan", "lugar at panahon ng kuwento", "isang paaralan sa umaga", "ang tauhan ay lugar ng kuwento", ["basahin ang kuwento", "itala ang mahahalagang bahagi", "ipaliwanag ang wakas"], "nakapagsusuri ang mag-aaral ng simpleng kuwento"],
    ["Pangngalan at Pandiwa", "gamitin nang wasto ang salitang ngalan at kilos", "pandiwa", "salitang nagsasaad ng kilos", "tumakbo si Ana sa palaruan", "ang pangngalan ay salitang kilos", ["hanapin ang tao, bagay, hayop, o lugar", "hanapin ang kilos", "bumuo ng pangungusap"], "nakabubuo ang mag-aaral ng malinaw na pangungusap"],
    ["Sanhi at Bunga", "ipaliwanag ang dahilan at resulta ng pangyayari", "sanhi", "dahilan kung bakit nangyari ang isang pangyayari", "Nalanta ang halaman dahil hindi nadiligan", "ang bunga ang dahilan ng pangyayari", ["hanapin ang pangyayari", "itanong kung bakit", "sabihin ang naging resulta"], "nakikilala ang mag-aaral ng sanhi at bunga"],
    ["Panitikan at Kultura", "unawain ang aral sa alamat, pabula, at kuwentong bayan", "aral", "mahalagang kaisipang natutuhan sa akda", "maging matapat sa kapwa", "walang kaugnayan ang panitikan sa kultura", ["basahin ang akda", "tukuyin ang suliranin", "ilahad ang aral"], "nakapaghahayag ang mag-aaral ng aral mula sa akda"],
    ["Alamat at Epiko", "suriin ang tauhan, kabayanihan, at paniniwala sa akda", "epiko", "mahabang tulang pasalaysay tungkol sa kabayanihan", "kuwento ng bayani na may pambihirang lakas", "ang epiko ay laging balita", ["kilalanin ang bayani", "itala ang pagsubok", "ipaliwanag ang pagpapahalaga"], "nakauunawa ang mag-aaral ng katangian ng epiko"],
    ["Nobela at Lipunan", "iugnay ang pangyayari sa akda sa kalagayan ng lipunan", "tema", "pangunahing kaisipan ng akda", "pagmamahal sa bayan bilang paksa", "ang tema ay pangalan lamang ng tauhan", ["kilalanin ang suliranin", "hanapin ang ebidensiya", "iugnay sa lipunan"], "nakapagsusuri ang mag-aaral ng tema at mensahe"],
    ["Retorika at Pangangatwiran", "gumamit ng pahayag na may malinaw na dahilan", "tesis", "pangunahing paninindigan sa isang sulatin", "dapat pangalagaan ang kalikasan dahil ito ay tahanan ng buhay", "ang argumento ay walang ebidensiya", ["sabihin ang paninindigan", "magbigay ng dahilan", "suportahan ng halimbawa"], "nakabubuo ang mag-aaral ng simpleng argumento"],
    ["Komunikasyon sa Akademikong Filipino", "gamitin ang wika sa talakayan, presentasyon, at sulatin", "rehistro", "antas o uri ng wikang angkop sa sitwasyon", "pormal na wika sa ulat pangklase", "pareho ang wika sa lahat ng sitwasyon", ["kilalanin ang tagapakinig", "piliin ang angkop na salita", "magsalita nang malinaw"], "nakapipili ang mag-aaral ng angkop na wikang gagamitin"],
    ["Pagbasa at Pagsusuri ng Teksto", "suriin ang layunin, tono, at ebidensiya sa teksto", "ebidensiya", "patunay na sumusuporta sa pahayag", "datos mula sa isang artikulo", "ang opinyon ay laging ebidensiya", ["basahin ang teksto", "hanapin ang pahayag", "suriin ang patunay"], "nakapagsusuri ang mag-aaral ng impormasyon sa teksto"],
    ["Pananaliksik at Akademikong Sulatin", "bumuo ng tanong, datos, at organisadong ulat", "sanggunian", "pinagmulan ng impormasyong ginamit", "aklat o artikulong ginamit sa ulat", "hindi kailangang banggitin ang pinagkunan", ["bumuo ng tanong", "mangalap ng datos", "isulat ang ulat"], "nakagagawa ang mag-aaral ng payak na pananaliksik"],
  ],
  ENGLISH: [
    ["Letters and Sounds", "identify letters, sounds, and simple words", "letter sound", "the sound a letter represents", "the sound /m/ in moon", "letters never stand for sounds", ["look at the letter", "say the sound", "blend it with another sound"], "students can read and say basic words"],
    ["Simple Sentences", "write complete sentences with naming and action parts", "sentence", "a group of words that tells a complete idea", "The child reads.", "a sentence does not need a complete idea", ["name who or what", "tell what happens", "end with punctuation"], "students can write clear simple sentences"],
    ["Story Elements", "identify characters, setting, problem, and ending", "character", "a person, animal, or being in a story", "the girl in a story about school", "setting means the problem of a story", ["read the story", "name the characters", "describe where and when it happens"], "students can retell a story using key elements"],
    ["Paragraph Building", "write a paragraph with a topic sentence and details", "topic sentence", "the sentence that tells the main idea of a paragraph", "My favorite place is the library.", "details do not support a topic sentence", ["choose one idea", "write the topic sentence", "add supporting details"], "students can write an organized paragraph"],
    ["Main Idea and Details", "find the central idea and supporting information", "main idea", "the most important thought in a text", "a paragraph about why trees are helpful", "a detail is always more important than the main idea", ["read the whole text", "ask what it is mostly about", "find details that support it"], "students can distinguish main idea from details"],
    ["Figurative Language", "recognize simile, metaphor, and personification", "simile", "a comparison using like or as", "The cloud is like cotton.", "figurative language is always literal", ["read the phrase", "identify the comparison", "explain the meaning"], "students can interpret common figurative language"],
    ["Essay Structure", "organize ideas into introduction, body, and conclusion", "thesis statement", "the sentence that states the main point of an essay", "Reading daily improves vocabulary and focus.", "an essay is only a list of random facts", ["plan the main point", "group supporting ideas", "write a conclusion"], "students can draft a short structured essay"],
    ["Narrative Writing", "write a story with plot, dialogue, and point of view", "plot", "the sequence of events in a story", "a character faces a challenge and solves it", "dialogue is never used in stories", ["choose a narrator", "plan events", "add dialogue and description"], "students can write an engaging narrative"],
    ["Argument Writing", "state a claim and support it with reasons and evidence", "claim", "a position or opinion that can be supported", "Schools should plant more trees.", "evidence is unrelated to a claim", ["state the claim", "give reasons", "support with evidence"], "students can write a basic argument paragraph"],
    ["Informational Texts", "analyze headings, facts, and text structures", "text structure", "the way information is organized", "cause and effect in an article about floods", "headings are not part of informational text", ["preview headings", "identify key facts", "name the structure"], "students can read informational texts efficiently"],
    ["Research and Citations", "gather information and cite sources responsibly", "citation", "a note that identifies the source of information", "listing the author and title of an article", "copying text without credit is acceptable", ["choose a reliable source", "take notes", "cite the source"], "students can avoid plagiarism in research"],
    ["Rhetoric and Persuasion", "analyze how speakers use appeals and language choices", "audience", "the people who receive a message", "students listening to a speech about recycling", "a writer never considers the audience", ["identify the audience", "study word choice", "evaluate the appeal"], "students can explain how persuasion works"],
    ["Academic Writing", "write clear, evidence-based academic paragraphs", "evidence", "information that supports an idea", "a statistic from a reliable report", "academic writing uses unsupported guesses", ["state the idea", "add evidence", "explain the connection"], "students can write formal paragraphs with support"],
  ],
};

const subjectSkills = {
  MATHEMATICS: "solve problems accurately and explain each step",
  SCIENCE: "observe evidence and explain natural patterns",
  FILIPINO: "gumamit ng malinaw na pagbasa, pagsulat, at pagsusuri",
  ENGLISH: "read, write, and communicate ideas clearly",
};

function slug(value) {
  return value
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/(^-|-$)/g, "");
}

function quizLines(subject, grade, lesson) {
  const [topic, skill, term, definition, example, misconception, process, outcome] = lesson;
  return [
    `1|What is the main focus of this module?|Memorizing unrelated facts|${skill}|Skipping practice activities|Changing the subject title|B`,
    `2|Which key term is explained in the lesson?|${term}|Random guess|Unrelated topic|Page number|A`,
    `3|What does "${term}" mean in this module?|A decoration in the lesson|A classroom rule only|${definition}|A type of quiz score|C`,
    `4|Which example fits the lesson topic?|${example}|Ignoring the instructions|Deleting the lesson file|Choosing answers without reading|A`,
    `5|Which idea is a misconception from the lesson?|${misconception}|Students should read carefully|Practice helps learning|Examples can clarify ideas|A`,
    `6|What is the first useful step when working on this lesson?|${process[0]}|Close the module|Skip the examples|Submit without answering|A`,
    `7|What should come after "${process[0]}"?|${process[1]}|Erase the activity|Change the subject|Ignore the question|A`,
    `8|Which action helps finish the learning task?|${process[2]}|Avoid checking the work|Guess every item|Leave the answer blank|A`,
    `9|What should a student be able to do after this module?|${outcome}|Forget the lesson|Use no examples|Avoid all practice|A`,
    `10|Why is this ${subject} lesson useful for ${grade}?|It builds a skill students can use in class|It removes the need to study|It replaces all subjects|It has no connection to learning|A`,
  ];
}

function content(subject, grade, lesson) {
  const [topic, skill, term, definition, example, misconception, process, outcome] = lesson;
  return `${subject} - ${grade}: ${topic}

Learning Goals
1. Understand the main idea of ${topic}.
2. Practice how to ${skill}.
3. Use examples to explain the lesson in your own words.
4. Check common mistakes before answering the quiz.

Core Lesson
This module helps ${grade} learners study ${topic}. In this lesson, students learn to ${skill}. The key term is "${term}", which means ${definition}.

Important Example
${example.charAt(0).toUpperCase() + example.slice(1)} is a helpful example because it shows how the idea appears in a real classroom task.

Step-by-Step Study Guide
1. ${process[0].charAt(0).toUpperCase() + process[0].slice(1)}.
2. ${process[1].charAt(0).toUpperCase() + process[1].slice(1)}.
3. ${process[2].charAt(0).toUpperCase() + process[2].slice(1)}.

Common Mistake to Avoid
Avoid this misconception: ${misconception}. A careful learner checks the definition, reads the example, and explains why the answer makes sense.

Academic Skill
This lesson strengthens the ability to ${subjectSkills[subject]}. Students should practice by reading the key term, explaining the example, and answering the review questions honestly.

Expected Output
After completing this module, ${outcome}.`;
}

function fileText(subject, grade, lesson) {
  const [topic, skill] = lesson;
  const title = `${grade} ${subject} Module: ${topic}`;
  const description = `${grade} ${subject} lesson about ${topic}; students learn to ${skill}.`;
  return `# LIKHA module import file
# Load this through Module Library > Import Module+Quiz.

SUBJECT=${subject}
TITLE=${title}
DESCRIPTION=${description}

CONTENT_START
${content(subject, grade, lesson)}
CONTENT_END

QUIZ_START
${quizLines(subject, grade, lesson).join("\n")}
QUIZ_END
`;
}

fs.rmSync(outputDir, { recursive: true, force: true });
fs.mkdirSync(outputDir, { recursive: true });

const index = [];
let count = 0;

for (const grade of gradeLevels) {
  for (const [subject, lessons] of Object.entries(subjects)) {
    const lesson = lessons[gradeLevels.indexOf(grade)];
    const fileName = `${slug(grade)}-${slug(subject)}-${slug(lesson[0])}.txt`;
    fs.writeFileSync(path.join(outputDir, fileName), fileText(subject, grade, lesson), "utf8");
    index.push(`${grade} | ${subject} | ${lesson[0]} | ${fileName}`);
    count += 1;
  }
}

fs.writeFileSync(
  path.join(outputDir, "README-IMPORT-PACK.txt"),
  `LIKHA Full Grade and Subject Import Pack

Generated files: ${count}
Coverage: Kindergarten through Grade 12
Subjects: MATHEMATICS, SCIENCE, FILIPINO, ENGLISH

How to load one module:
1. Open the LIKHA app.
2. Login.
3. Open Module Library.
4. Click Import Module+Quiz.
5. Select one .txt file from this folder.

Each import file creates:
- 1 module
- 1 lesson content text file
- 10 quiz questions

Index:
${index.join("\n")}
`,
  "utf8"
);

console.log(`Generated ${count} LIKHA import files in ${outputDir}`);
