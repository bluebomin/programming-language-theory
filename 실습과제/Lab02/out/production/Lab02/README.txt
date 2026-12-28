프로그래밍언어론 Lab 2 시작 코드 (2026)

[구현할 부분]  코드에서 "Lab 2" 주석이 있는 곳
  Parser.java: read, print, while 문 / bexp(관계), expr(논리) / factor·primary의 !, true, false, ( <expr> )
  AST.java: display 메소드 (Decl, Assignment, Binary는 예시로 제공)

[컴파일과 실행]
  javac -encoding UTF-8 *.java
  java Parser test\hi0.s        (파일 실행)
  java Parser                    (대화형: 빈 줄을 입력하면 명령어가 끝남)

[IntelliJ IDEA]
  1) 프로젝트 만들기
     File > New > Project... > Java 를 고르고, Build system은 IntelliJ,
     JDK는 21 이상을 선택한다. Add sample code는 끄고 Create를 누른다.

  2) 파일 복사
     .java 파일들은 프로젝트의 src 폴더 바로 아래에(패키지 없이),
     test 폴더는 프로젝트 폴더(src와 같은 위치)에 복사한다.
       프로젝트 폴더
         src\    AST.java Lexer.java Parser.java Sint.java State.java Token.java
         test\   시험 프로그램

  3) 인코딩
     File > Settings > Editor > File Encodings 에서
     Global Encoding과 Project Encoding을 UTF-8로 설정한다.

  4) 실행 설정
     Parser.java를 열고 main 메소드 왼쪽의 ▶ > Run 'Parser.main()'을 한 번 실행한다.
     (실행 설정이 만들어진다. 인자가 없으므로 대화형 모드로 실행된다.)
     Run > Edit Configurations... 에서 Parser 항목을 고르고
       Program arguments : test\hi0.s  처럼 시험 프로그램을 지정한다.
       Working directory : 프로젝트 폴더 (기본값 그대로 둔다)
     hi1.s처럼 같은 이름의 .in 파일이 있는 프로그램은 read 입력을 그 파일에서 받는다.
       Modify options > Redirect input 을 켜고, Redirect input from 에서
       폴더 아이콘으로 test\hi1.in 을 고른다. (다른 프로그램을 실행할 때는 끈다)

  5) 실행
     Shift+F10 (Run > Run 'Parser'). 코드를 고친 뒤에도 Shift+F10을 누르면 다시 빌드하고 실행한다.
     대화형 모드는 Program arguments를 비우고 실행한 뒤, 아래 Run 창에 입력한다.

[시험 프로그램]  test 폴더
  expr.s
  hi0.s
  hi1.in
  hi1.s
  hi2.in
  hi2.s
  hi3.in
  hi3.s
  hi4.s
  hi5.s
  hi6.s
  hi7.s
  lab2demo.s
