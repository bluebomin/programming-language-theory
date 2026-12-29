// do-while 문 테스트 (Lab 3): 조건이 거짓이어도 한 번은 실행
let int i = 10; in
    do {
        print i;
        i = i + 1;
    } while (i < 3);
    i = 0;
    do i = i + 1; while (i < 5);
    print i;
end;
